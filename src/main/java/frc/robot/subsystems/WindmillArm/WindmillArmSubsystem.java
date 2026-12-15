package frc.robot.subsystems.WindmillArm;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DynamicMotionMagicVoltage;
import com.ctre.phoenix6.controls.StrictFollower;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import org.littletonrobotics.junction.Logger;

import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;

public class WindmillArmSubsystem extends SubsystemBase{
    
    private static WindmillArmSubsystem instance;

    public double testRotationSetpoint;

    private TalonFX armMotor = new TalonFX(0, Constants.CAN_BUS_NAME);
    private TalonFX armFollower = new TalonFX(0, Constants.CAN_BUS_NAME);

    private CANcoder absoluteEncoder = new CANcoder(0, Constants.CAN_BUS_NAME);

    private TalonFXConfiguration cfg = new TalonFXConfiguration();
    private CANcoderConfiguration ecfg = new CANcoderConfiguration();

    WindmillArmStates state = WindmillArmStates.TESTING;

    private double position;

    final DynamicMotionMagicVoltage m_request = new DynamicMotionMagicVoltage(0, 0, 0);

    public enum WindmillArmStates {
        UP,
        DOWN,
        STRAIGHT,
        SCORING_POS,
        TESTING
    }

    public WindmillArmSubsystem() {
        configureMotors();
    }

    //get the rotation restriction as a function of the elevator height
    //get the position continuously from the elevatorsubsystem class
    /*
     * if (elevatorheight <= wheel clip threshold) X
     * assume the entire windmill arm is the thickness of its widest point V
    */

    private void configureMotors() {
        ecfg.MagnetSensor.AbsoluteSensorDiscontinuityPoint = 0.5;
        ecfg.MagnetSensor.SensorDirection = SensorDirectionValue.CounterClockwise_Positive;
        ecfg.MagnetSensor.MagnetOffset = 0.0; // Set offset in rotations (e.g., -0.25) [0.6.10]
        
        absoluteEncoder.getConfigurator().apply(ecfg);

        cfg.MotorOutput.NeutralMode = NeutralModeValue.Brake; //temp for when default neutral mode is coast
        cfg.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
        cfg.CurrentLimits.StatorCurrentLimitEnable = true;
        cfg.CurrentLimits.StatorCurrentLimit = 80;

        cfg.Feedback.FeedbackRemoteSensorID = absoluteEncoder.getDeviceID();
        cfg.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.RemoteCANcoder;
        cfg.Feedback.SensorToMechanismRatio = 1.0;
        cfg.Feedback.RotorToSensorRatio = 12.8;

        //Motion Magic
        var slot0Configs = cfg.Slot0;
        slot0Configs.kS = logMMKS.get();
        slot0Configs.kV = logMMKV.get();
        slot0Configs.kA = logMMKA.get();
        slot0Configs.kP = logMMKP.get();
        slot0Configs.kI = logMMKI.get();
        slot0Configs.kD = logMMKD.get();
        slot0Configs.kG = logMMKG.get();
        slot0Configs.GravityType = GravityTypeValue.Elevator_Static;

        armMotor.getConfigurator().apply(cfg);
        armFollower.getConfigurator().apply(cfg);

        armFollower.setControl(new StrictFollower(armMotor.getDeviceID()));
        // motorWheelsFollower.stopMotor();
    }

    public void applyState() {
        switch(state) {
            case DOWN:
                setSetpoint(WindmillArmConstants.WindmillArmRotationSetpoints.downRoations);
                break;
            case SCORING_POS:
                setSetpoint(WindmillArmConstants.WindmillArmRotationSetpoints.scoringPosRotations);
                break;
            case STRAIGHT:
                setSetpoint(WindmillArmConstants.WindmillArmRotationSetpoints.straightPositions);
                break;
            case TESTING:
                setSetpoint(testRotationSetpoint);
                break;
            case UP:
                setSetpoint(WindmillArmConstants.WindmillArmRotationSetpoints.upRotations);
                break;
            default:
                break;
        }
    }

    public void setState(WindmillArmStates state) {
        this.state = state;
    }

    public void setSetpoint(double position) {
        this.position = position;
        armMotor.setControl(m_request.withPosition(position).withVelocity(0).withAcceleration(0).withJerk(0));
    }

    //getter methods
    public WindmillArmStates getState() {
        return state;
    }

    public double getSetpoint() {
        return position;
    }

    public double getPosition() {
        return armMotor.getPosition().getValueAsDouble();
    }

    public double getVelocity() {
        return armMotor.getVelocity().getValueAsDouble();
    }

    public double getSupplyCurrent() {
        return armMotor.getSupplyCurrent().getValueAsDouble();
    }

    public utility getVoltages() {
        return new utility(armMotor.getMotorVoltage().getValueAsDouble(), armFollower.getMotorVoltage().getValueAsDouble());
    }

    @Override
    public void periodic() {
        //publish logs or smth
    }

    public InstantCommand setStateCommand(WindmillArmStates state) {
        return new InstantCommand(() -> setState(state), this);
    }

    public InstantCommand setStateTestCommand(double testRotationSetpoint) {
        return new InstantCommand(() -> {setState(this.state = WindmillArmStates.TESTING); this.testRotationSetpoint = testRotationSetpoint;}, this);
    }

    public InstantCommand updatePIDs() {
        return new InstantCommand(() -> {configureMotors(); m_request.withAcceleration(logMMAccel.get()).withVelocity(logMMVeloc.get()).withJerk(0);});
    }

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
    //--------------------------------------------------//

    public record utility(double firstValue, double secondValue) {}

    public static WindmillArmSubsystem getInstance() {
        if (instance == null) {
            instance = new WindmillArmSubsystem();
        }
        return instance;
    }
}
