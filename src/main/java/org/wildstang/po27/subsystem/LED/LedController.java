package org.wildstang.po27.subsystem.LED;

import org.wildstang.framework.Core;
import org.wildstang.framework.hardware.WsCANBus;
import org.wildstang.framework.hardware.WsGamepad;
import org.wildstang.framework.opmode.OpModeEnum;
import org.wildstang.framework.subsystem.Subsystem;
import org.wildstang.po27.robot.CANConstants;
import org.wildstang.po27.robot.WsSubsystems;
import org.wildstang.po27.subsystem.targeting.WsLocalization;

import com.ctre.phoenix6.configs.CANdleConfiguration;
import com.ctre.phoenix6.controls.SingleFadeAnimation;
import com.ctre.phoenix6.hardware.CANdle;
import com.ctre.phoenix6.signals.RGBWColor;
import com.ctre.phoenix6.signals.StatusLedWhenActiveValue;
import com.ctre.phoenix6.signals.StripTypeValue;

import org.wpilib.driverstation.MatchState;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;


public class LedController extends Subsystem {

    private WsLocalization localization;
    private CANdleConfiguration config = new CANdleConfiguration();

    // private RainbowAnimation rainbow = new RainbowAnimation(0, 62);
    private SingleFadeAnimation fade = new SingleFadeAnimation(0, 62);
    // private SolidColor color = new SolidColor(0, 62);

    private RGBWColor red = new RGBWColor(255,0,0);
    private RGBWColor blue = new RGBWColor(0,0,255);
    private RGBWColor green = new RGBWColor(0,255,0);
    // private RGBWColor cyan = new RGBWColor(0, 255, 255);
    private RGBWColor purple = new RGBWColor(255, 0, 255);

    private boolean isAuto = true;

    private String gameData = "";
    private double matchTime = 0;

    private CANdle led = new CANdle(CANConstants.CANDLE, WsCANBus.S0);

    private final TelemetryTable ledLog = Telemetry.getTable("LED");

    public LedController(){
        config.LED.StripType = StripTypeValue.GRB;
        config.LED.BrightnessScalar = 1.0;
        config.CANdleFeatures.StatusLedWhenActive = StatusLedWhenActiveValue.Disabled;
        led.getConfigurator().apply(config); 
    }

    @Override
    public void applyChanges(){
        if (Core.getInstance().isBlue() && isAuto){
            led.setControl(fade.withColor(blue));
        } else if (isAuto){
            led.setControl(fade.withColor(red));
        } else if (localization.targetInView()){
            led.setControl(fade.withColor(green));
        } else {
            led.setControl(fade.withColor(purple));
        }

        displayMatchInfo();
    }

    @Override
    public void inputUpdate(OpModeEnum opMode, WsGamepad driver, WsGamepad operator) {
        isAuto = false;
    }

    @Override 
    public void autoUpdate(OpModeEnum autoMode){}

    @Override
    public void initSubsystems() {   
        localization = (WsLocalization) Core.getInstance().getSubsystemManager().getSubsystem(WsSubsystems.WS_LOCALIZATION);
    }

    @Override
    public void resetState() {
    }

    public String getName() {
        return "Led Controller";
    }

    public void startAuto(){
        isAuto = false;
    }
    public void displayMatchInfo(){
        matchTime = MatchState.getMatchTime();
        gameData = MatchState.getGameData().get();

        ledLog.log("# Match Time", matchTime);
        ledLog.log("# Game info", gameData);
    }
}
