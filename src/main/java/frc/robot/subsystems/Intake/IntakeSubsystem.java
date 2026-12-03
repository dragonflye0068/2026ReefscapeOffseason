package frc.robot.subsystems.Intake;

import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class IntakeSubsystem extends SubsystemBase {
    
    private static IntakeSubsystem instance;

    private TalonFX leftMotor = new TalonFX(0, "null");
    private TalonFX rightMotor = new TalonFX(0, "null");

    private TalonFX intakeMotor = new TalonFX(0, "null");

    public IntakeSubsystem() {

    }

    @Override
    public void periodic() {

    }

    public static IntakeSubsystem getInstance() {
        if (instance == null) {
            instance = new IntakeSubsystem();
        }
        return instance;
    }

}
