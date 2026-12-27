package org.wildstang.framework.subsystem.swerve;

import org.wildstang.framework.hardware.WsGamepad;
import org.wildstang.framework.opmode.OpModeEnum;
import org.wildstang.framework.subsystem.Subsystem;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;


public abstract class SwerveDriveTemplate extends Subsystem{

    public abstract void setGyro(Rotation2d angle);

    public abstract void setToAuto();

    public abstract void setToTeleop();

    public abstract void setAutoValues(ChassisVelocities speeds, Pose2d pose);

    public abstract void setAutoValues(AutoMove move);

    public abstract void resetTranslation(Translation2d translation);

    public abstract Rotation2d getGyroAngle();

    public abstract boolean isAtPosition();

    public abstract boolean isAtPosition(Distance tolerance);

    public abstract boolean isAtRotation();

    public abstract boolean isAtRotation(Angle tolerance);

    public abstract Pose2d getCurrentPose();

    public void inputUpdate(OpModeEnum opMode, WsGamepad driver, WsGamepad operator) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'inputUpdate'");
    }

}
