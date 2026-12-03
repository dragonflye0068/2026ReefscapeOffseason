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

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class EndEffectorSubsystem extends SubsystemBase{
    
    private static EndEffectorSubsystem instance;

    TalonFXConfiguration cfg = new TalonFXConfiguration();
    VoltageOut voltageRequest = new VoltageOut(0).withEnableFOC(true);

    public EndEffectorSubsystem() {
        configureMotors();
    }

    private void configureMotors() {
    

    /* Configure Motion Magic */
    MotionMagicConfigs mm = cfg.MotionMagic;
    mm.withMotionMagicCruiseVelocity(RotationsPerSecond.of(5)) // 5 (mechanism) rotations per second cruise
      .withMotionMagicAcceleration(RotationsPerSecondPerSecond.of(10)) // Take approximately 0.5 seconds to reach max vel
      // Take approximately 0.1 seconds to reach max accel 
      .withMotionMagicJerk(RotationsPerSecondPerSecond.per(Second).of(100));

    Slot0Configs slot0 = cfg.Slot0;
    slot0.kS = logMMKS.get(); // Add 0.25 V output to overcome static friction
    slot0.kV = logMMKV.get(); // A velocity target of 1 rps results in 0.12 V output
    slot0.kA = logMMKA.get(); // An acceleration of 1 rps/s requires 0.01 V output
    slot0.kP = logMMKP.get(); // A position error of 0.2 rotations results in 12 V output
    slot0.kI = logMMKI.get(); // No output for integrated error
    slot0.kD = logMMKD.get(); // A velocity error of 1 rps results in 0.5 V output
    }

    @Override
    public void periodic() {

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
