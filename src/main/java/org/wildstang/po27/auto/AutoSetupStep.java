package org.wildstang.po27.auto;

import org.wildstang.framework.auto.AutoStep;
import org.wildstang.framework.Core;
import org.wildstang.framework.subsystem.swerve.AutoMove;
import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.LED.LedController;
import org.wildstang.po27.subsystem.swerve.SwerveDrive;
import org.wildstang.po27.subsystem.swerve.SwerveDrive.AutoMode;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

public class AutoSetupStep extends AutoStep{

    private Rotation2d heading;
    private SwerveDrive swerve;
    private Pose2d startPose;
    private LedController led;

    /**
     * Setup the robot at start of autonomous
     * @param startingPose the pose the robot starts at
     * @param alliance // Set alliance in Core
     */
    public AutoSetupStep(Pose2d startingPose){
        startPose = startingPose;
        heading = startingPose.getRotation();
        Core.getInstance().setAlliance();
        led = (LedController) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.LED);
        swerve = (SwerveDrive) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.SWERVE_DRIVE);
        swerve.setGyro(heading);
        swerve.resetTranslation(startPose.getTranslation());
        swerve.setToAuto();
        swerve.setAutoValues(new AutoMove(AutoMode.POINT, startPose));
    }

    public void onStart(){
        swerve.setGyro(heading);
        swerve.resetTranslation(startPose.getTranslation());
        swerve.setToAuto();
        swerve.setAutoValues(new AutoMove(AutoMode.POINT, startPose));
        led.startAuto();
    }

    public void update(){
        this.setFinished();
    }
    public void initialize(){
    }
    public String getName(){
        return "Auto Setup Step";
    }
    
}
