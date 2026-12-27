package org.wildstang.po27.subsystem.targeting;

import org.littletonrobotics.junction.LogTable;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.inputs.LoggableInputs;

import com.limelightvision.LEDMode;
import com.limelightvision.Limelight;
import com.limelightvision.PoseEstimate;

public class WsGamePieceLL implements LoggableInputs {


    public PoseEstimate alliance3D;
    public int tid;
    public boolean tv;
    public double tx;
    public double ty;
    public double ta;
    public Limelight camera;

    // Name of Limelight
    public String CameraID;

    /*
     * Argument is String ID of the limelight networktable entry, aka what it's called
     */
    public WsGamePieceLL(String CameraID){
        this.CameraID = CameraID;
        camera = new Limelight(CameraID);
    }

    /**
     * Updates all values to the latest value
     */
    public void update(){  
        tv = camera.hasTarget();
        tx = camera.getTXDegrees();
        ty = camera.getTYDegrees();
        ta = camera.getTargetAreaPercent();

        Logger.processInputs("Vision/Camera/" + CameraID, this);
    }
    /*
     * returns true if a target is seen, false otherwise
     */
    public boolean targetInView(){
        return tv;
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

    @Override
    public void toLog(LogTable table) {
        //table.put("alliance3D", alliance3D);
        table.put("tid", tid);
        table.put("tv", tv);
        table.put("tx", tx);
        table.put("ty", ty);
        table.put("ta", ta);
    }

    @Override
    public void fromLog(LogTable table) {
        //alliance3D = table.get("alliance3D", alliance3D);
        tid = table.get("tid", tid);
        tv = table.get("tv", tv);
        tx = table.get("tx", tx);
        ty = table.get("ty", ty);
        ta = table.get("ta", ta);        
    }
}