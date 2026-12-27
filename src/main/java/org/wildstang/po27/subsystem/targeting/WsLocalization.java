package org.wildstang.po27.subsystem.targeting;

import org.wildstang.framework.subsystem.Subsystem;
import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.swerve.SwerveDrive;

import com.limelightvision.Limelight;
import com.limelightvision.PoseEstimate;

import org.wildstang.framework.Core;
import org.wildstang.framework.hardware.WsGamepad;
import org.wildstang.framework.opmode.OpModeEnum;
import org.wpilib.math.geometry.Pose2d;

import java.util.Arrays;
import java.util.function.DoubleSupplier;

import org.wpilib.math.geometry.Translation2d;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.StructPublisher;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;

public class WsLocalization extends Subsystem {

    private WsAprilTagLL left;
    private WsAprilTagLL right;
    private WsAprilTagLL back;

    private WsAprilTagLL[] cameras;
    private PoseEstimate bestEstimate;
    private WsAprilTagLL bestCamera;
    private DoubleSupplier yaw;
    
    public SwerveDrive swerve;

    public boolean targetInView = false;
    private boolean gyroReset = false;

    public TelemetryTable visionLog = Telemetry.getTable("Vision");

    StructPublisher<Pose2d> bestEstimatePosePublisher = 
        NetworkTableInstance.getDefault().getStructTopic("bestEstimatePose", Pose2d.struct).publish();

    @Override
    public void inputUpdate(OpModeEnum opMode, WsGamepad driver, WsGamepad operator) {
        gyroReset = operator.getStartButton() || driver.getDpadUpButton();
    }

    @Override 
    public void autoUpdate(OpModeEnum opMode){}

    @Override
    public void initSubsystems() {
        swerve = (SwerveDrive) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.SWERVE_DRIVE);
        yaw = swerve::getMegaTag2Yaw;
        left = new WsAprilTagLL("limelight-left");
        right = new WsAprilTagLL("limelight-right");
        back = new WsAprilTagLL("limelight-back");
        cameras = new WsAprilTagLL[] {left, right, back};
    }

    @Override
    public void applyChanges() {
        Limelight.setSharedRobotOrientation(yaw.getAsDouble());
        left.getLatestData();
        right.getLatestData();
        back.getLatestData();
        
        if(left.numTagsSeen() == 0 && right.numTagsSeen() == 0 && back.numTagsSeen() == 0 ){

            visionLog.log("Vision/BestCamera", "none");
            visionLog.log("Localization TID", 0);
            visionLog.log("Best StdDev", 0);

            targetInView = false;

        } else {

            bestEstimate = getBestEstimate();
            targetInView = true;
            if (gyroReset){
                 swerve.setGyro(bestCamera.getGyroReset());
            }
            bestEstimatePosePublisher.set(bestEstimate.pose);
            swerve.addVisionMeasurement(bestEstimate.pose, bestEstimate.timestampSeconds);
        }
    }

    private PoseEstimate getBestEstimate(){

        PoseEstimate leftEstimate = left.getEstimate(); 
        PoseEstimate rightEstimate = right.getEstimate();
        PoseEstimate backEstimate = back.getEstimate();
        PoseEstimate[] estimates = new PoseEstimate[]{leftEstimate, rightEstimate, backEstimate};
        
        int numTargetsSeen = 1;
        double bestDev = 9999;
        int bestIndex = -1;
        
        for (int i = 0; i < estimates.length; i++){
            if (estimates[i].rawFiducials.length > numTargetsSeen){
                numTargetsSeen = estimates[i].rawFiducials.length;
                bestDev = getStdDev(estimates[i]);
                bestIndex = i;
            } else if (estimates[i].rawFiducials.length == numTargetsSeen){
                if (getStdDev(estimates[i]) < bestDev){
                    numTargetsSeen = estimates[i].rawFiducials.length;
                    bestDev = getStdDev(estimates[i]);
                    bestIndex = i;
                }
            }
        }

        visionLog.log("Vision/BestCamera", cameras[bestIndex].CameraID);
        visionLog.log("Localization TID", cameras[bestIndex].tid);
        visionLog.log("Best StdDev", bestDev);
        bestCamera = cameras[bestIndex];
        return (bestIndex==0) ? leftEstimate : (bestIndex==1) ? rightEstimate : backEstimate;

    }

    private double getStdDev(PoseEstimate bestEstimate) {
        return 
            Math.pow(Arrays.stream(bestEstimate.rawFiducials).mapToDouble(
                    fiducial -> fiducial.getDistanceToCamera()).min().getAsDouble(),2) / bestEstimate.fieldedTagCount;
    }

    @Override
    public void resetState() {
        left.getLatestData();
        right.getLatestData();
        back.getLatestData();
    } 

    // YEAR SUBSYSTEM ACCESS METHODS

    public double turnToTarget(Translation2d target) {
        double offsetX = target.getX() - swerve.getCurrentPose().getX();
        double offsetY = target.getY() - swerve.getCurrentPose().getY();
        return (Math.toDegrees(Math.atan2(offsetY, offsetX)));
    }

    public String getName() {
        return "Ws Localization";
    }

    public WsAprilTagLL getLeftCamera(){
        return left;
    }

    public WsAprilTagLL getRightCamera(){
        return right;
    }

    public WsAprilTagLL getBackCamera(){
        return back;
    }

    public boolean targetInView(){
        return targetInView;
    }
}