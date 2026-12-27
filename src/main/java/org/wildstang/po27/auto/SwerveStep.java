package org.wildstang.po27.auto;

import org.wildstang.framework.auto.AutoStep;
import org.wildstang.framework.Core;
import org.wildstang.framework.subsystem.swerve.AutoMove;
import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.swerve.SwerveDrive;
import org.wildstang.po27.subsystem.swerve.SwerveDrive.AutoMode;

import org.wpilib.system.Timer;

public class SwerveStep extends AutoStep{

    private AutoMove[] autoMove;
    private SwerveDrive swerve;

    private int index = 0;
    private Timer timer = new Timer();
    private boolean firstRun = false;

    public SwerveStep(AutoMove[] inputs){
        this.autoMove = inputs;
        this.swerve = (SwerveDrive) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.SWERVE_DRIVE);
    }
    public SwerveStep(AutoMove input){
        this(new AutoMove[]{input});
    }
    @Override
    public void onStart() {
        swerve.setToAuto();
    }

    @Override
    public void update() {
        if (!firstRun){
            timer.start();
            firstRun = true;
        }
        //send autoMove[index] to swerve
        swerve.setAutoValues(autoMove[index]);

        if (index == autoMove.length-1){

            //terminations based on autoMove[index].autoMode
            if (autoMove[index].autoMode == AutoMode.SNAKE){
                if (swerve.isAtPosition(autoMove[index].positionTolerance)){
                    swerve.setAutoValues(new AutoMove(AutoMode.POINT, autoMove[index].pose, 1.0, 0.0));
                    setFinished();
                    return;
                }
            } else if (autoMove[index].autoMode == AutoMode.POINT){
                if (swerve.isAtPosition(autoMove[index].positionTolerance) && swerve.isAtRotation(autoMove[index].angleTolerance)){
                    swerve.setAutoValues(new AutoMove(AutoMode.POINT, autoMove[index].pose, 1.0, 0.0));
                    setFinished();
                    return;
                }
            }

        } else {

            //advance conditions based on autoMove[index].autoMode
            if (autoMove[index].autoMode == AutoMode.SNAKE){
                if (swerve.isAtPosition(autoMove[index].positionTolerance)){
                    index++;
                    timer.reset();
                }
            } else if (autoMove[index].autoMode == AutoMode.POINT){
                if (swerve.isAtPosition(autoMove[index].positionTolerance) && swerve.isAtRotation(autoMove[index].angleTolerance)){
                    index++;
                    timer.reset();
                }
            }

        }

    }

    @Override
    public String getName() {
        return "Swerve Step";
    }
    
}
