package org.wildstang.po27.subsystem.swerve;

import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.RadiansPerSecond;
import static org.wpilib.units.Units.RotationsPerSecond;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveModule.SteerRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;
import com.ctre.phoenix6.swerve.utility.PhoenixPIDController;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.units.measure.LinearVelocity;

public class WsSwerveRequest {
    private SwerveRequest.FieldCentric driveCommand = new SwerveRequest.FieldCentric()
        .withDriveRequestType(DriveRequestType.OpenLoopVoltage)
        .withSteerRequestType(SteerRequestType.Position);
    private SwerveRequest.FieldCentricFacingAngle driveLockedCommand = new SwerveRequest.FieldCentricFacingAngle()
        .withDriveRequestType(DriveRequestType.OpenLoopVoltage)
        .withSteerRequestType(SteerRequestType.Position);
    private SwerveRequest.SwerveDriveBrake cross = new SwerveRequest.SwerveDriveBrake()
        .withDriveRequestType(DriveRequestType.OpenLoopVoltage)
        .withSteerRequestType(SteerRequestType.Position); 
    
    public WsSwerveRequest(){
        driveLockedCommand.HeadingController = new PhoenixPIDController(DriveConstants.heading_P, 0.0, DriveConstants.heading_D);
        driveLockedCommand.HeadingController.enableContinuousInput(-Math.PI, Math.PI);
    }

    public SwerveRequest getCross(){
        return cross;
    }
    public SwerveRequest getRotLocked(double horizontalPower, double verticalPower, Rotation2d rotTarget){
        return getRotLocked(horizontalPower, verticalPower, rotTarget, 1.0);
    }
    public SwerveRequest getRotLocked(double horizontalPower, double verticalPower, Rotation2d rotTarget, double maxPower){
        return driveLockedCommand.withVelocityX(verticalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withVelocityY(horizontalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withTargetDirection(rotTarget)
                .withRotationalDeadband(DriveConstants.DEADBAND);
    }

    public SwerveRequest getManual(double horizontalPower, double verticalPower, double rotationPower){
        return getManual(horizontalPower, verticalPower, rotationPower, 1.0);
    }
    public SwerveRequest getManual(double horizontalPower, double verticalPower, double rotationPower, double maxPower){
        return driveCommand.withVelocityX(verticalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withVelocityY(horizontalPower  * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withRotationalRate(rotationPower * Math.abs(rotationPower/maxPower) * RotationsPerSecond.of(2.5).in(RadiansPerSecond));
    }

    public SwerveRequest getSnake(double horizontalPower, double verticalPower){
        return getSnake(horizontalPower, verticalPower, 1.0);
    }
    public SwerveRequest getSnake(double horizontalPower, double verticalPower, double maxPower){
        if (verticalPower != 0 || horizontalPower != 0) {
            return driveLockedCommand.withVelocityX(verticalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withVelocityY(horizontalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
                .withTargetDirection(Rotation2d.fromRadians(Math.atan2(horizontalPower, verticalPower)))
                .withRotationalDeadband(DriveConstants.DEADBAND);
        }
        return driveCommand.withVelocityX(verticalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
            .withVelocityY(horizontalPower * DriveConstants.maxSpeed.in(MetersPerSecond)*maxPower)
            .withRotationalRate(0);
    }

    public SwerveRequest getDriveToPoint(Pose2d swervePose, Pose2d targetPose){
        return getDriveToPoint(swervePose, targetPose, 1.0, 0.0);
    }
    public SwerveRequest getDriveToPoint(Pose2d swervePose, Pose2d targetPose, double maxPower){
        return getDriveToPoint(swervePose, targetPose, maxPower, 0.0);
    }
    public SwerveRequest getDriveToPoint(Pose2d swervePose, Pose2d targetPose, double maxPower, double minPower){
        double magnitude = targetPose.getTranslation().getDistance(swervePose.getTranslation())*DriveConstants.ALIGN_POINT;
        Rotation2d direction = targetPose.getTranslation().minus(swervePose.getTranslation()).getAngle().get();
        if (Math.abs(magnitude) > maxPower) magnitude = maxPower * Math.signum(magnitude);
        if (Math.abs(magnitude) < minPower) magnitude = minPower * Math.signum(magnitude);
        return driveLockedCommand.withVelocityX(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.cos(direction.getRadians()))
            .withVelocityY(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.sin(direction.getRadians()))
            .withTargetDirection(targetPose.getRotation()).withRotationalDeadband(DriveConstants.DEADBAND);
    }

    public SwerveRequest getDriveSnakeToPoint(Pose2d swervePose, Pose2d targetPose){
        return getDriveSnakeToPoint(swervePose, targetPose, 1.0, 0.0);
    }
    public SwerveRequest getDriveSnakeToPoint(Pose2d swervePose, Pose2d targetPose, double maxPower){
        return getDriveSnakeToPoint(swervePose, targetPose, maxPower, 0.0);
    }
    public SwerveRequest getDriveSnakeToPoint(Pose2d swervePose, Pose2d targetPose, double maxPower, double minPower){
        double magnitude = targetPose.getTranslation().getDistance(swervePose.getTranslation())*DriveConstants.ALIGN_POINT;
        Rotation2d direction = targetPose.getTranslation().minus(swervePose.getTranslation()).getAngle().get();
        if (Math.abs(magnitude) > maxPower) magnitude = maxPower * Math.signum(magnitude);
        if (Math.abs(magnitude) < minPower) magnitude = minPower * Math.signum(magnitude);
        if (Math.abs(magnitude) < 0.05) {
            return driveLockedCommand.withVelocityX(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.cos(direction.getRadians()))
                .withVelocityY(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.sin(direction.getRadians()))
                .withTargetDirection(direction).withRotationalDeadband(DriveConstants.DEADBAND);
        }
        return driveCommand.withVelocityX(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.cos(direction.getRadians()))
            .withVelocityY(DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.sin(direction.getRadians()))
            .withRotationalRate(0.0);
    }

    public SwerveRequest getPathRequest(Pose2d swervePose, Pose2d targetPose, LinearVelocity xSpeed, LinearVelocity ySpeed){
        double magnitude = targetPose.getTranslation().getDistance(swervePose.getTranslation())*DriveConstants.ALIGN_PATH;
        Rotation2d direction = targetPose.getTranslation().minus(swervePose.getTranslation()).getAngle().get();
        return driveLockedCommand.withVelocityX(xSpeed.in(MetersPerSecond) + DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.cos(direction.getRadians()))
            .withVelocityY(ySpeed.in(MetersPerSecond) + DriveConstants.maxSpeed.in(MetersPerSecond)*magnitude*Math.sin(direction.getRadians()))
            .withTargetDirection(targetPose.getRotation())
            .withRotationalDeadband(DriveConstants.DEADBAND);
    }
}