package org.wildstang.po27.subsystem.swerve;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.Radians;

import org.wildstang.framework.Core;
import org.wildstang.framework.hardware.WsGamepad;
import org.wildstang.framework.opmode.OpModeEnum;
import org.wildstang.framework.subsystem.swerve.AutoMove;
import org.wildstang.framework.subsystem.swerve.SwerveDriveTemplate;
import org.wildstang.framework.subsystem.swerve.swerveCTRE;
// import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.targeting.VisionConsts;
// import org.wildstang.po27.subsystem.targeting.WsLocalization;

import com.ctre.phoenix6.swerve.SwerveDrivetrain.SwerveDriveState;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.kinematics.SwerveModuleVelocity;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.StructArrayPublisher;
import org.wpilib.networktables.StructPublisher;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.LinearVelocity;

/**Class: SwerveDrive
 * inputs: driver left joystick x/y, right joystick x, right trigger, right bumper, select, face buttons all, gyro
 * outputs: four swerveModule objects
 * description: controls a swerve drive for four swerveModules through autonomous and teleoperated control
 */
public class SwerveDrive extends SwerveDriveTemplate {
    
    public enum GameMode {TELEOP, AUTO, TEST};
    private GameMode gameMode = GameMode.TELEOP;
    public enum TeleopMode {MANUAL, ROTLOCKED, SNAKE, POINT, BRAKE};
    private TeleopMode teleopMode = TeleopMode.MANUAL;
    public enum AutoMode {POINT, SNAKE, PATH};
    private AutoMode autoMode = AutoMode.POINT;
    private AutoMove autoMove = new AutoMove(AutoMode.POINT, new Pose2d(), 1.0, 0.0);
    private ChassisVelocities pathSpeeds;

    private double horizontalPower = 0;
    private double verticalPower = 0;
    private double rotationPower = 0;
    private Rotation2d rotTarget = new Rotation2d();

    private swerveCTRE swerve = new swerveCTRE(DriveConstants.swerveCTREconsts, 
        DriveConstants.frontLeft, DriveConstants.frontRight, DriveConstants.backLeft, DriveConstants.backRight);
    private WsSwerveRequest swerveRequest = new WsSwerveRequest();
    StructArrayPublisher<SwerveModuleVelocity> moduleStatePublisher = 
        NetworkTableInstance.getDefault().getStructArrayTopic("ModuleStates", SwerveModuleVelocity.struct).publish();
    StructArrayPublisher<SwerveModuleVelocity> moduleIdealPublisher = 
        NetworkTableInstance.getDefault().getStructArrayTopic("Module real states", SwerveModuleVelocity.struct).publish();
    public ChassisVelocities speeds;
    private SwerveDriveState swerveState;
    private Pose2d swervePose;
    private Rotation2d swerveGyro;
    // private WsLocalization localization;
    private Pose2d targetPose = new Pose2d();
    StructPublisher<Pose2d> targetPosePublisher = 
        NetworkTableInstance.getDefault().getStructTopic("targetPose", Pose2d.struct).publish();
    StructPublisher<Pose2d> swervePosePublisher = 
        NetworkTableInstance.getDefault().getStructTopic("swervePose", Pose2d.struct).publish();
    private final TelemetryTable swerveLog = Telemetry.getTable("Swerve Drive");


    @Override
    public void inputUpdate(OpModeEnum opMode, WsGamepad driver, WsGamepad operator) {
        //replace with OpModes determining GameMode
        if (gameMode == GameMode.AUTO) gameMode = GameMode.TELEOP;

        //get joysticks and inputs
        horizontalPower = -scaleDeadband(driver.getLeftX(), DriveConstants.DEADBAND);
        verticalPower = scaleDeadband(driver.getLeftY(), DriveConstants.DEADBAND);
        rotationPower = -driver.getRightX()*Math.abs(driver.getRightY());
        rotationPower = scaleDeadband(rotationPower, DriveConstants.DEADBAND);
        
        // Determine what mode we are in
        //right bumper is snake mode
        if (driver.getRightBumperButton()){
            teleopMode = TeleopMode.SNAKE;
        } else if (teleopMode == TeleopMode.SNAKE){
             rotTarget = getGyroAngle();
            teleopMode = TeleopMode.ROTLOCKED;
        }
        //cardinal direction heading locks
        if (driver.getFaceUpButtonPressed() && driver.getFaceUpButton()){
            teleopMode = TeleopMode.ROTLOCKED;
            if (driver.getFaceLeftButton()) rotTarget = Rotation2d.fromDegrees(45);
            else if (driver.getFaceRightButton()) rotTarget = Rotation2d.fromDegrees(315);
            else  rotTarget = Rotation2d.fromDegrees(0);
        }
        if (driver.getFaceLeftButtonPressed() && driver.getFaceLeftButton()){
            teleopMode = TeleopMode.ROTLOCKED;
            if (driver.getFaceUpButton()) rotTarget = Rotation2d.fromDegrees(45);
            else if (driver.getFaceDownButton()) rotTarget = Rotation2d.fromDegrees(135);
            else rotTarget = Rotation2d.fromDegrees(90);
        }
        if (driver.getFaceDownButtonPressed() && driver.getFaceDownButton()){
            teleopMode = TeleopMode.ROTLOCKED;
            if (driver.getFaceLeftButton()) rotTarget = Rotation2d.fromDegrees(135);
            else if (driver.getFaceRightButton()) rotTarget = Rotation2d.fromDegrees(225);
            else rotTarget = Rotation2d.fromDegrees(180);
        }
        if (driver.getFaceRightButtonPressed() && driver.getFaceRightButton()){
            teleopMode = TeleopMode.ROTLOCKED;
            if (driver.getFaceUpButton()) rotTarget = Rotation2d.fromDegrees(315);
            else if (driver.getFaceDownButton()) rotTarget = Rotation2d.fromDegrees(225);
            else rotTarget = Rotation2d.fromDegrees(270);
        }
        
        if (rotationPower != 0){
            teleopMode = TeleopMode.MANUAL;
        }
        
        //reset gyro
        if (driver.getBackButtonPressed() && driver.getBackButton()) {
            swerve.resetRotation(Rotation2d.fromDegrees(0));
            rotTarget = Rotation2d.fromDegrees(0);
        }
    }

    @Override 
    public void autoUpdate(OpModeEnum opMode){}

    public void initSubsystems() {
        // localization = (WsLocalization) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.WS_LOCALIZATION);
    }

    @Override
    public void applyChanges() {
        swerveState = swerve.getState();
        swervePose = swerveState.Pose;
        swerveGyro = swervePose.getRotation();

        if (gameMode == GameMode.TELEOP) {
            switch (teleopMode){
                case MANUAL:
                    swerve.setControl(this.swerveRequest.getManual(
                        horizontalPower, verticalPower, rotationPower, 1.0));
                break;

                case ROTLOCKED:
                    swerve.setControl(this.swerveRequest.getRotLocked(
                        horizontalPower, verticalPower, rotTarget, 1.0));
                break;

                case SNAKE:
                    swerve.setControl(this.swerveRequest.getSnake(
                        horizontalPower, verticalPower, 1.0));
                break;

                case POINT:
                    swerve.setControl(this.swerveRequest.getDriveToPoint(swervePose, targetPose));
                break;

                case BRAKE:
                    swerve.setControl(this.swerveRequest.getCross());
                break;
            }

        } else if (gameMode == GameMode.AUTO) {
            switch (autoMode){
                case POINT:
                    swerve.setControl(this.swerveRequest.getDriveToPoint(swervePose, autoMove.pose, autoMove.maxPower, autoMove.minPower));
                break;

                case SNAKE:
                    swerve.setControl(this.swerveRequest.getDriveSnakeToPoint(swervePose, autoMove.pose, autoMove.maxPower, autoMove.minPower));
                break;

                case PATH:
                    swerve.setControl(this.swerveRequest.getPathRequest(swervePose, targetPose, 
                        MetersPerSecond.of(pathSpeeds.vx), MetersPerSecond.of(pathSpeeds.vy)));
                break;
            }
        }
            
        swerveLog.log("horizontal Power", horizontalPower);
        swerveLog.log("vertical Power", verticalPower);
        swerveLog.log("rotationPower", rotationPower);
        swerveLog.log("Rotation target", rotTarget.getDegrees());
        swerveLog.log("Gyro Reading", swerveGyro.getDegrees());//getGyroAngle());
        swerveLog.log("Drive mode", gameMode.toString());
        swerveLog.log("Teleop Mode", teleopMode.toString());
        swerveLog.log("@ speed", speedMagnitude().in(MetersPerSecond));
        targetPosePublisher.set(targetPose);
        swervePosePublisher.set(swervePose);
        moduleStatePublisher.set(moduleStates());
        moduleIdealPublisher.set(modulesStatesSim());
    }
    
    @Override
    public void resetState() {
        setToTeleop();
        swerveState = swerve.getState();
        swervePose = swerveState.Pose;
        swerveGyro = swervePose.getRotation();
    }

    public String getName() {
        return "Swerve Drive";
    }

    /** sets the drive to teleop/cross, and sets drive motors to coast */
    public void setToTeleop() {
        gameMode = GameMode.TELEOP;
        teleopMode = TeleopMode.MANUAL;
        horizontalPower = 0;
        verticalPower = 0;
        rotationPower = 0;
    }

    /**sets the drive to autonomous */
    public void setToAuto() {
        gameMode = GameMode.AUTO;
    }

    public void setAutoValues(AutoMove data){
        autoMove = data;
        targetPose = autoMove.pose;
        autoMode = data.autoMode;
    }
    public void setAutoValues(ChassisVelocities speeds, Pose2d pose){
        targetPose = pose;
        pathSpeeds = speeds;
        autoMode = AutoMode.PATH;
    }
    public void resetTranslation(Translation2d translation){
        swerve.resetTranslation(translation);
    }     
    /**
     * Resets the gyro, and sets it the input number of degrees
     * Used for starting the match at a non-0 angle
     * @param degrees the current value the gyro should read
     */
    public void setGyro(Rotation2d angle) {
        swerve.resetRotation(angle);
        rotTarget = angle;
        teleopMode = TeleopMode.ROTLOCKED;
    }

    public Rotation2d getGyroAngle() {
        return swerveGyro;
    }  

    /**
     * Doesn't need to use gyroReading since it isn't used as an input
     * @return Returns the field relative CCW gyro angle for use with Limelight MegaTag2
     */
    public double getMegaTag2Yaw(){
        return getGyroAngle().plus(Core.getInstance().isBlue() ? Rotation2d.fromDegrees(0) : Rotation2d.fromDegrees(180)).getDegrees();
    }
    public LinearVelocity speedMagnitude(){
        return MetersPerSecond.of(Math.sqrt(Math.pow(speeds().vx, 2) + Math.pow(speeds().vy, 2)));
    }
    public Pose2d getCurrentPose(){
        return swervePose;
    }

    public ChassisVelocities speeds() {
        return swerveState.Velocity;
    }

    public SwerveModuleVelocity[] moduleStates() {
        return new SwerveModuleVelocity[]{swerve.getModule(0).getCurrentVelocity(), swerve.getModule(1).getCurrentVelocity(), 
            swerve.getModule(2).getCurrentVelocity(), swerve.getModule(3).getCurrentVelocity()};
    }
    public SwerveModuleVelocity[] modulesStatesSim(){
        return new SwerveModuleVelocity[]{swerve.getModule(0).getTargetVelocity(), swerve.getModule(1).getTargetVelocity(),
            swerve.getModule(2).getTargetVelocity(), swerve.getModule(3).getTargetVelocity()};
    }

    public boolean isAtPosition() {
            return isAtPosition(DriveConstants.POSITION_TOLERANCE);
    }
    public boolean isAtPosition(Distance tolerance) {
        if (tolerance.in(Meters)==0) return true;
        return swervePose.getTranslation().getDistance(targetPose.getTranslation()) < tolerance.in(Meters);
    }
    public boolean isAtRotation(){
        return isAtRotation(DriveConstants.HEADING_TOLERANCE);
    }
    public boolean isAtRotation(Angle tolerance){
        if (tolerance.in(Radians)==0) return true;
        return Math.abs(swervePose.getRotation().minus(targetPose.getRotation()).getDegrees()) < tolerance.in(Degrees);
    }
    public Pose2d addVisionMeasurement(Pose2d visionPose, double timestamp){
        swerve.addVisionMeasurement(visionPose, timestamp, VisionConsts.standardDeviations);
        return swerve.getState().Pose;
    }

    public swerveCTRE getSwerveCTRE(){
        return swerve;
    }
    public double scaleDeadband(double input, double deadband){
        if (Math.abs(input) < Math.abs(deadband)) return 0.0;
        return Math.signum(input)*((Math.abs(input) - deadband) / (1.0 - deadband));
    }
}