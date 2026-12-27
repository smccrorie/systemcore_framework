package org.wildstang.po27.opmode;

import org.wildstang.framework.Core;
import org.wildstang.framework.opmode.AutoOpMode;
import org.wildstang.framework.subsystem.swerve.AutoMove;
import org.wildstang.po27.auto.AutoSetupStep;
import org.wildstang.po27.auto.SwerveStep;
import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.swerve.SwerveDrive;
import org.wildstang.po27.subsystem.swerve.SwerveDrive.AutoMode;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

public class SampleAutoProgram extends AutoOpMode{

    SwerveDrive swerve;

    @Override
    protected void initProgram() {
        swerve = (SwerveDrive) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.SWERVE_DRIVE);
    }

    @Override
    protected void defineSteps() {
        addStep(new AutoSetupStep(new Pose2d(0, 0, new Rotation2d(0))));
        addStep((new SwerveStep(new AutoMove(AutoMode.POINT, new Pose2d(1.0, 0.0, new Rotation2d(0))))));
    }
    
}
