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
    }

    @Override
    public void periodic() {}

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
