package frc.robot.subsystems.Elevator;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DynamicMotionMagicVoltage;
import com.ctre.phoenix6.controls.StrictFollower;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
//import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj2.command.InstantCommand;
//import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
//import frc.robot.subsystems.Intake.IntakeConstants;
import frc.robot.Constants;

public class ElevatorSubsystem extends SubsystemBase{

    //table of contents
    //21-26 declare motors and things

    public enum ElevatorStates {
        TESTING,
        ZEROING,
        STORE,
        L1,
        L2,
        L3,
        L4,
        DOWN,
        UP
    }
    
    private static ElevatorSubsystem instance;

    private double testRotationSetpoint;

    ElevatorStates currentState = ElevatorStates.TESTING;
    private TalonFX leftMotor = new TalonFX(ElevatorConstants.ElevatorIDs.LEFT_MOTOR_ID, Constants.CAN_BUS_NAME);
    private TalonFX rightMotor = new TalonFX(ElevatorConstants.ElevatorIDs.RIGHT_MOTOR_ID, Constants.CAN_BUS_NAME);

    private TalonFXConfiguration motorConfig = new TalonFXConfiguration();

    private double setpoint;

    final DynamicMotionMagicVoltage m_request = new DynamicMotionMagicVoltage(0, 0, 0);
    private VoltageOut voltageRequest = new VoltageOut(0.0).withEnableFOC(true);

    public ElevatorSubsystem() {
        configureMotors();
    }

    private void configureMotors() {
        //check this often and change with phoenix tuner accordingly
        //risk of spinning in wrong direction
        //make sure the left/right invert values are correct
        motorConfig.MotionMagic.MotionMagicAcceleration = logMMAccel.get();
        motorConfig.MotionMagic.MotionMagicCruiseVelocity = logMMVeloc.get();

        motorConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake; //temp for when default neutral mode is coast
        motorConfig.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
        motorConfig.CurrentLimits.StatorCurrentLimitEnable = true;
        motorConfig.CurrentLimits.StatorCurrentLimit = 80;

        //Motion Magic
        var slot0Configs = motorConfig.Slot0;
        slot0Configs.kS = logMMKS.get();
        slot0Configs.kV = logMMKV.get();
        slot0Configs.kA = logMMKA.get();
        slot0Configs.kP = logMMKP.get();
        slot0Configs.kI = logMMKI.get();
        slot0Configs.kD = logMMKD.get();
        slot0Configs.kG = logMMKG.get();
        slot0Configs.GravityType = GravityTypeValue.Elevator_Static;

        leftMotor.getConfigurator().apply(motorConfig);
        rightMotor.getConfigurator().apply(motorConfig);

        rightMotor.setControl(new StrictFollower(leftMotor.getDeviceID()));
        // motorWheelsFollower.stopMotor();
    }

    public void applyState() {
        switch (currentState) {
            case DOWN:
                //down
                break;
            case L1:
                //set the setpoint, every time a setpoint is set the elevator changes?
                //but how are we going to fit that with the constants?
                //maybe set the setpoint to the stuff from the constants file
                setSetpoint(ElevatorConstants.ElevatorPositions.L1_MOTOR_ROTATIONS);
                break;
            case L2:
                setSetpoint(ElevatorConstants.ElevatorPositions.L2_MOTOR_ROTATIONS);
                break;
            case L3:
                setSetpoint(ElevatorConstants.ElevatorPositions.L3_MOTOR_ROTATIONS);
                break;
            case L4:
                setSetpoint(ElevatorConstants.ElevatorPositions.L4_MOTOR_ROTATIONS);
                break;
            case STORE:
                setSetpoint(ElevatorConstants.ElevatorPositions.STORE);
                break;
            case UP:
                setSetpoint(ElevatorConstants.ElevatorPositions.HIGH_BARGE_ROTATIONS);
                break;
            case ZEROING:
                leftMotor.setControl(voltageRequest.withOutput(0.3));
                if (isZeroingDone()) currentState = ElevatorStates.DOWN;
                break;
            case TESTING:
                setSetpoint(testRotationSetpoint);
                break;
            default:
                break;
            
        }
    }

    public void setState(ElevatorStates state) {
        this.currentState = state;
    }

    public boolean isZeroingDone() {
        return leftMotor.getVelocity().getValueAsDouble() <= 0.1;
    }

    private void setSetpoint(double position) {
        this.setpoint = position;
        leftMotor.setControl(m_request.withPosition(position));
    }

    public double getPosition() {
        return leftMotor.getPosition().getValueAsDouble();
    }

    public double getVelocity() {
        return leftMotor.getVelocity().getValueAsDouble();
    }

    public double getSupplyCurrent() {
        return leftMotor.getSupplyCurrent().getValueAsDouble();
    }

    public double getSetpoint() {
        return setpoint;
    }

    public utility getVoltages() {
        return new utility(leftMotor.getMotorVoltage().getValueAsDouble(), rightMotor.getMotorVoltage().getValueAsDouble());
    }

    public ElevatorStates getState() {
        return currentState;
    }

    @Override
    public void periodic() {
        applyState();
    }

    public record utility(double firstValue, double secondValue) {}
    
    //--------------------------------------------------//
    private LoggedNetworkNumber logMMVeloc = new LoggedNetworkNumber("/Tuning/Intake/Angle/Velocity", 30); //95
    private LoggedNetworkNumber logMMAccel = new LoggedNetworkNumber("/Tuning/Intake/Angle/Acceleration", 45); //120


    private LoggedNetworkNumber logMMKS = new LoggedNetworkNumber("/Tuning/Intake/Angle/kS", 0.275); // .145
    private LoggedNetworkNumber logMMKV = new LoggedNetworkNumber("/Tuning/Intake/Angle/kV", 0.0); // .2
    private LoggedNetworkNumber logMMKA = new LoggedNetworkNumber("/Tuning/Intake/Angle/kA", 0); // 0
    private LoggedNetworkNumber logMMKP = new LoggedNetworkNumber("/Tuning/Intake/Angle/kP", 100); // 48
    private LoggedNetworkNumber logMMKI = new LoggedNetworkNumber("/Tuning/Intake/Angle/kI", 0); // 0
    private LoggedNetworkNumber logMMKD = new LoggedNetworkNumber("/Tuning/Intake/Angle/kD", 3.5); // 0.1
    private LoggedNetworkNumber logMMKG = new LoggedNetworkNumber("/Tuning/Intake/Angle/kG", 0.0); // 0

    private LoggedNetworkNumber logIntakeTarget = new LoggedNetworkNumber("/Tuning/Intake/Angle/Intaking Target", 0.052);
    private LoggedNetworkNumber logIntakingTarget = new LoggedNetworkNumber("/Tuning/Intake/Wheels/Target", 5);
    //--------------------------------------------------//
    
    public InstantCommand setStateCommand(ElevatorStates state) {
        return new InstantCommand(() -> setState(state), this);
    }

    public InstantCommand setStateTestCommand(double testRotationSetpoint) {
        return new InstantCommand(() -> {setState(currentState = ElevatorStates.TESTING); this.testRotationSetpoint = testRotationSetpoint;}, this);
    }

    public InstantCommand updatePIDs() {
        return new InstantCommand(() -> {configureMotors(); m_request.withAcceleration(0).withVelocity(0).withJerk(0);});
    }

    public static ElevatorSubsystem getInstance() {
        if (instance == null) {
            instance = new ElevatorSubsystem();
        }
        return instance;
    }
}
