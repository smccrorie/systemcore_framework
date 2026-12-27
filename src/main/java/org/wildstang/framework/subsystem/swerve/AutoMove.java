package org.wildstang.framework.subsystem.swerve;

import org.wildstang.po27.subsystem.swerve.DriveConstants;
import org.wildstang.po27.subsystem.swerve.SwerveDrive.AutoMode;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;

public class AutoMove {

    public AutoMode autoMode;
    public Pose2d pose;
    public double maxPower;
    public double minPower;
    public Distance positionTolerance;
    public Angle angleTolerance;
    
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose, double i_maxPower, double i_minPower, Distance i_positionTolerance, Angle i_angleTolerance){
        this.autoMode = i_autoMode;
        this.pose = i_pose;
        this.maxPower = i_maxPower;
        this.minPower = i_minPower;
        this.positionTolerance = i_positionTolerance;
        this.angleTolerance = i_angleTolerance;
    }
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose, double i_maxPower){
        this(i_autoMode, i_pose, i_maxPower, DriveConstants.DEFAULT_MINPOWER, DriveConstants.POSITION_TOLERANCE, DriveConstants.HEADING_TOLERANCE);
    }
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose, double i_maxPower, double i_minPower){
        this(i_autoMode, i_pose, i_maxPower, i_minPower, DriveConstants.POSITION_TOLERANCE, DriveConstants.HEADING_TOLERANCE);
    }
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose, double i_maxPower, double i_minPower, Distance i_positionTolerance){
        this(i_autoMode, i_pose, i_maxPower, i_minPower, i_positionTolerance, DriveConstants.HEADING_TOLERANCE);
    }
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose, double i_maxPower, Distance i_positionTolerance){
        this(i_autoMode, i_pose, i_maxPower, 0.0, i_positionTolerance, DriveConstants.HEADING_TOLERANCE);
    }
    public AutoMove(AutoMode i_autoMode, Pose2d i_pose){
        this(i_autoMode, i_pose, DriveConstants.DEFAULT_MAXPOWER, DriveConstants.DEFAULT_MINPOWER, DriveConstants.POSITION_TOLERANCE, DriveConstants.HEADING_TOLERANCE);
    }
}
