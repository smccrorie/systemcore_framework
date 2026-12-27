package org.wildstang.po27.subsystem.swerve;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;
import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.Rotations;

import org.wildstang.framework.hardware.WsCANBus;
import org.wildstang.po27.robot.CANConstants;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.Pigeon2Configuration;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.StaticFeedforwardSignValue;
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import com.ctre.phoenix6.swerve.SwerveModuleConstantsFactory;
import com.ctre.phoenix6.swerve.SwerveModuleConstants.ClosedLoopOutputType;
import com.ctre.phoenix6.swerve.SwerveModuleConstants.DriveMotorArrangement;
import com.ctre.phoenix6.swerve.SwerveModuleConstants.SteerFeedbackType;
import com.ctre.phoenix6.swerve.SwerveModuleConstants.SteerMotorArrangement;

import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.LinearVelocity;

public final class DriveConstants {
    /** How far is close enough to our target position (m)  */
    public static final Distance POSITION_TOLERANCE = Meters.of(0.15);
    /** How far is close enough to our target direction (deg) */
    public static final Angle HEADING_TOLERANCE = Degrees.of(2.5);
    /**P Loop for Translating to a point */
    public static final double ALIGN_POINT = 0.42;
    /**P Loop for aligning to a path */
    public static final double ALIGN_PATH = 0.2;
    /**deadband of the controller's joysticks */
    public static final double DEADBAND = 0.05;

    //heading PID value
    public static final double heading_P = 7.0;
    //heading PID value
    public static final double heading_D = 0.0;

    //default power values for AutoMove creation
    public static final double DEFAULT_MAXPOWER = 1.0;
    public static final double DEFAULT_MINPOWER = 0.0;

    //steer PID values
    private static final Slot0Configs steerGains = new Slot0Configs()
        .withKP(60).withKI(0).withKD(0.5)
        .withKS(0.1).withKV(1.16).withKA(0)
        .withStaticFeedforwardSign(StaticFeedforwardSignValue.UseClosedLoopSign);
    //drive PID values
    private static final Slot0Configs driveGains = new Slot0Configs()
        .withKP(0.1).withKI(0).withKD(0).withKS(0).withKV(0.124);
    private static final ClosedLoopOutputType steerClosedLoopOutput = ClosedLoopOutputType.Voltage;
    private static final ClosedLoopOutputType driveClosedLoopOutput = ClosedLoopOutputType.Voltage;
    private static final DriveMotorArrangement driveType = DriveMotorArrangement.TalonFX_Integrated;
    private static final SteerMotorArrangement steertype = SteerMotorArrangement.TalonFX_Integrated;
    private static final SteerFeedbackType steerEncoder = SteerFeedbackType.FusedCANcoder;

    //current it takes wheels to slip when against a wall
    private static final double slipCurrent = 120;
    //drive with 70A stator and 50A supply limits
    private static final TalonFXConfiguration driveInitialConfig = new TalonFXConfiguration()
        .withCurrentLimits(new CurrentLimitsConfigs().withStatorCurrentLimit(70).withStatorCurrentLimitEnable(true)
        .withSupplyCurrentLimit(50).withSupplyCurrentLimitEnable(true));
    //steer with 60A stator and 30A supply limits
    private static final TalonFXConfiguration steerInitialConfig = new TalonFXConfiguration()
        .withCurrentLimits(new CurrentLimitsConfigs().withStatorCurrentLimit(60).withStatorCurrentLimitEnable(true)
        .withSupplyCurrentLimit(30).withSupplyCurrentLimitEnable(true));
    private static final CANcoderConfiguration encoderInitialConfigs = new CANcoderConfiguration();
    private static final Pigeon2Configuration pigeonConfigs = null;
    //name of the can bus
    public static final CANBus canBus = WsCANBus.driveCANivore;
    
    //find this from swerve website
    public static final LinearVelocity maxSpeed = MetersPerSecond.of(5.91);//was 5.74
    //ratio of drive rotations to angle rotations when rotating swerve pod
    private static final double coupleRatio = 5.4;
    //drive gear ratio
    private static final double driveRatio = 6.48;
    //steer gear ratio
    private static final double steerRatio = 12.1;
    //empirically find this, 2910 had 1.95
    private static final Distance wheelRadius = Inches.of(1.98);
    private static final boolean invertLeft = false;
    private static final boolean invertRight = true;
    //width to center of wheel
    private static final Distance halfWidth = Inches.of(12.25);
    //length to center of wheel
    private static final Distance halfLength = Inches.of(9.75);

    //bevel gear points to the left
    //find magnet offset
    private static final Angle FL_encoderOffset = Rotations.of(0.2365);
    //find magnet offset
    private static final Angle FR_encoderOffset = Rotations.of(-0.2947);//.2832
    //find magnet offset
    private static final Angle BL_encoderOffset = Rotations.of(-0.4353);
    //find magnet offset
    private static final Angle BR_encoderOffset = Rotations.of(-0.3018);

    public static final SwerveDrivetrainConstants swerveCTREconsts = new SwerveDrivetrainConstants()
        .withNetwork(canBus)
        .withPigeon2Id(CANConstants.GYRO)
        .withPigeon2Configs(pigeonConfigs);
    private static final SwerveModuleConstantsFactory<TalonFXConfiguration, TalonFXConfiguration,CANcoderConfiguration> creator = 
        new SwerveModuleConstantsFactory<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>()
            .withDriveMotorGearRatio(driveRatio)
            .withSteerMotorGearRatio(steerRatio)
            .withCouplingGearRatio(coupleRatio)
            .withWheelRadius(wheelRadius)
            .withSteerMotorGains(steerGains)
            .withDriveMotorGains(driveGains)
            .withSteerMotorClosedLoopOutput(steerClosedLoopOutput)
            .withDriveMotorClosedLoopOutput(driveClosedLoopOutput)
            .withSlipCurrent(slipCurrent)
            .withSpeedAt12Volts(maxSpeed)
            .withDriveFrictionVoltage(0.25)
            .withSteerFrictionVoltage(0.2)
            .withDriveInertia(0.01)
            .withSteerInertia(0.01)
            .withDriveMotorType(driveType)
            .withSteerMotorType(steertype)
            .withFeedbackSource(steerEncoder)
            .withDriveMotorInitialConfigs(driveInitialConfig)
            .withSteerMotorInitialConfigs(steerInitialConfig)
            .withEncoderInitialConfigs(encoderInitialConfigs);
    
    public static final SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration> frontLeft = 
        creator.createModuleConstants(CANConstants.ANGLE1, CANConstants.DRIVE1, CANConstants.FL_ENCODER, FL_encoderOffset,
            halfLength, halfWidth, invertLeft, true, false);
    public static final SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration> frontRight = 
        creator.createModuleConstants(CANConstants.ANGLE2, CANConstants.DRIVE2, CANConstants.FR_ENCODER, FR_encoderOffset,
            halfLength, halfWidth.unaryMinus(), invertRight, true, false);
    public static final SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration> backLeft = 
        creator.createModuleConstants(CANConstants.ANGLE3, CANConstants.DRIVE3, CANConstants.BL_ENCODER, BL_encoderOffset,
            halfLength.unaryMinus(), halfWidth, invertLeft, true, false);
    public static final SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration> backRight = 
        creator.createModuleConstants(CANConstants.ANGLE4, CANConstants.DRIVE4, CANConstants.BR_ENCODER, BR_encoderOffset,
            halfLength.unaryMinus(), halfWidth.unaryMinus(), invertRight, true, false);
}


