package org.wildstang.po27.robot;

import org.wildstang.framework.Core;
import org.wildstang.framework.subsystem.Subsystem;
import org.wildstang.framework.subsystem.SubsystemEnum;
import org.wildstang.po27.subsystem.GamepadTest;
import org.wildstang.po27.subsystem.LoopTimer;
import org.wildstang.po27.subsystem.MotorControl;
import org.wildstang.po27.subsystem.LED.LedController;
import org.wildstang.po27.subsystem.swerve.SwerveDrive;
import org.wildstang.po27.subsystem.targeting.WsLocalization;

public enum WsSubsystems implements SubsystemEnum {

    LOOP_TIMER("Loop Timer", LoopTimer.class),
    GAMEPAD("Gamepad", GamepadTest.class),
    MOTOR_CONTROL("Motor", MotorControl.class),
    WS_LOCALIZATION("Ws Localization", WsLocalization.class),
    SWERVE_DRIVE("Swerve Drive", SwerveDrive.class),
    LED("LED Controller", LedController.class);

    private String mName;
    private Class<? extends Subsystem> mSubsystemClass;
    private boolean mEnabled;

    WsSubsystems(String pName, Class<? extends Subsystem> pSubsystemClass, boolean pEnabled) {
        mName = pName;
        mSubsystemClass = pSubsystemClass;
        mEnabled = pEnabled;
    }

    WsSubsystems(String pName, Class<? extends Subsystem> pSubsystemClass) {
        this(pName, pSubsystemClass, true);
    }

    @Override
    public String getName() {
        return mName;
    }

    @Override
    public Class<? extends Subsystem> getSubsystemClass() {
        return mSubsystemClass;
    }

    @Override
    public boolean isEnabled() {
        return mEnabled;
    }
    
    public Subsystem get() {
        return Core.getInstance().getSubsystemManager().getSubsystem(this);
    }

}
