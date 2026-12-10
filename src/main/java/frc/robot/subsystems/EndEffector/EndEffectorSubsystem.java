package frc.robot.subsystems.EndEffector;

import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.RotationsPerSecondPerSecond;
import static edu.wpi.first.units.Units.Second;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class EndEffectorSubsystem extends SubsystemBase{
    
    private static EndEffectorSubsystem instance;

    TalonFXConfiguration cfg = new TalonFXConfiguration();
    VoltageOut voltageRequest = new VoltageOut(0).withEnableFOC(true);

    private TalonFX motor = new TalonFX(0, "null");

    public enum EndEffectorStates {
        
    }

    public EndEffectorSubsystem() {
    }

    public void configureMotors() {
        //check this often and change with phoenix tuner accordingly
        //risk of spinning in wrong direction
        //make sure the left/right invert values are correct
        cfg.MotionMagic.MotionMagicAcceleration = logMMAccel.get();
        cfg.MotionMagic.MotionMagicCruiseVelocity = logMMVeloc.get();

        cfg.MotorOutput.NeutralMode = NeutralModeValue.Brake; //temp for when default neutral mode is coast
        cfg.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
        cfg.CurrentLimits.StatorCurrentLimitEnable = true;
        cfg.CurrentLimits.StatorCurrentLimit = 80;

        //Magic Motion
        var slot0Configs = cfg.Slot0;
        slot0Configs.kS = logMMKS.get();
        slot0Configs.kV = logMMKV.get();
        slot0Configs.kA = logMMKA.get();
        slot0Configs.kP = logMMKP.get();
        slot0Configs.kI = logMMKI.get();
        slot0Configs.kD = logMMKD.get();
        slot0Configs.kG = logMMKG.get();
        slot0Configs.GravityType = GravityTypeValue.Elevator_Static;

        motor.getConfigurator().apply(cfg);
    }

    @Override
    public void periodic() {}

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

    public static EndEffectorSubsystem getInstance() {
        if (instance == null) {
            instance = new EndEffectorSubsystem();
        }
        return instance;
    }
    //how to organize this, as in what will we work on next
    //how to deal with the mess of the system
    //how to generate swerve code
    //how do you program an elevator
    //how to read the old code
}
