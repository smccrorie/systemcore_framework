package org.wildstang.po27.subsystem.targeting;

import org.wildstang.framework.Core;

import com.limelightvision.LEDMode;
import com.limelightvision.Limelight;
import com.limelightvision.PoseEstimate;
import com.limelightvision.PoseEstimateType;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.StructPublisher;

public class WsAprilTagLL {

    public PoseEstimate alliance3D;
    public int tid;
    public int numTargets;
    StructPublisher<Pose2d> posePublisher;
    private Limelight camera;

    // Name of Limelight
    public String CameraID;

    /*
     * Argument is String ID of the limelight networktable entry, aka what it's called
     */
    public WsAprilTagLL(String CameraID){
        posePublisher = NetworkTableInstance.getDefault().getStructTopic(CameraID + "/metatag2 alliance pose", Pose2d.struct).publish();
        this.CameraID = CameraID;
        this.camera = new Limelight(CameraID);
    }

    /**
     * Updates all values to the latest value
     */
    public void getLatestData(){
        
        alliance3D = camera.getPoseEstimate(Core.getInstance().isBlue() ? 
            PoseEstimateType.MT2_WPIBLUE : PoseEstimateType.MT2_WPIRED);
        tid = alliance3D.rawFiducials.length > 0 ? alliance3D.rawFiducials[0].fiducialId : 0;
        numTargets = alliance3D.fieldedTagCount; // true if we see a target, false if none in view    

        if (targetInView() && alliance3D.pose.getX() != 0.0 && alliance3D.pose.getY() != 0.0) {
            posePublisher.set(alliance3D.pose);
        } 
    }

    public PoseEstimate getEstimate(){
        return alliance3D;
    }
    /*
     * returns true if a target is seen, false otherwise
     */
    public boolean targetInView(){
        return numTargets > 0;
    }
    public int numTagsSeen(){
        return alliance3D.rawFiducials.length;
    }
    /*
     * Sets the pipeline (0-9) with argument
     */
    public void setPipeline(int pipeline){
        camera.setPipelineIndex(pipeline);
    }

    public enum LEDState { DEFAULT, OFF, BLINK, ON}
    /*
     * Sets what the LED lights do
     */
    public void setLED(LEDState state){
        switch (state) {
            case DEFAULT:
                camera.setLEDMode(LEDMode.PIPELINE_CONTROL);
            case OFF:
                camera.setLEDMode(LEDMode.FORCE_OFF);
            case BLINK:
                camera.setLEDMode(LEDMode.FORCE_BLINK);
            case ON:
                camera.setLEDMode(LEDMode.FORCE_ON);
        }
    }
    public Rotation2d getGyroReset(){
        PoseEstimate mega1 = camera.getPoseEstimate(Core.getInstance().isBlue() ? 
            PoseEstimateType.MT1_WPIBLUE : PoseEstimateType.MT1_WPIRED);
        return mega1.pose.getRotation();
    }
}