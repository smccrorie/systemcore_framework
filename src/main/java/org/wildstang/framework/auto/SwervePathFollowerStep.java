package org.wildstang.framework.auto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Optional;

import org.wildstang.framework.subsystem.swerve.SwerveDriveTemplate;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.StructArrayPublisher;
import org.wpilib.system.Filesystem;
import org.wpilib.system.Timer;
import choreo.*;
import choreo.trajectory.SwerveSample;
import choreo.trajectory.Trajectory;

import com.google.gson.Gson;

public class SwervePathFollowerStep extends AutoStep {

    private final Optional<Trajectory<SwerveSample>> pathtraj;


    private SwerveDriveTemplate m_drive;
    private SwerveSample sample;
    private ChassisVelocities sampleVel;

    private Timer timer;


    private final double endTime;
    StructArrayPublisher<Pose2d> trajPublisher;

    /** Sets the robot to track a new path
     * finishes after all values have been read to robot
     * @param pathData double[][] that contains path, should be from \frc\paths
     * @param drive the swerveDrive subsystem
     */
    public SwervePathFollowerStep(String pathData, SwerveDriveTemplate drive) {
        pathtraj = Choreo.loadTrajectory(pathData);
        m_drive = drive;
        timer = new Timer();
        endTime = pathtraj.get().getTotalTime();
        trajPublisher = NetworkTableInstance.getDefault().getStructArrayTopic("Traj Pose", Pose2d.struct).publish();

    }

    @Override
    public void onStart() {
        //start path
        m_drive.setToAuto();
        timer.start();
        trajPublisher.set(pathtraj.get().getPoses());
    }

    @Override
    public void update() {
        if (timer.get() >= endTime) {
            sample = pathtraj.get().getFinalSample(false).get();
            //Log.warn("Final pose err x: " + Double.toString(sample.x - drivePose.getX()) + "y: " + Double.toString(sample.y - drivePose.getY()));
            m_drive.setAutoValues(new ChassisVelocities(), sample.getPose());
            setFinished();
        } else {
            sample = pathtraj.get().sampleAt(timer.get(), false).get();
            sampleVel = sample.getChassisSpeeds().discretize(0.02);

            m_drive.setAutoValues(sampleVel, sample.getPose());
        }
    }

    @Override
    public String getName() {
        return "Swerve Path Follower";
    }

    @SuppressWarnings("unchecked")
    public Trajectory<SwerveSample> getTraj(String fileName){
        Gson gson = new Gson();
        var tempfile = Filesystem.getDeployDirectory();
        var traj_dir = new File(tempfile, "choreo");

        var traj_file = new File(traj_dir, fileName + ".traj");
        try {
            var reader = new BufferedReader(new FileReader(traj_file));
            return  gson.fromJson(reader, Trajectory.class);
        } catch (Exception ex) {
            //DriverStation.reportError("Choreo Trajectory get Error", ex.getStackTrace());
        }return new Trajectory<SwerveSample>(null, null, null, null);
    }
}