package frc.robot.subsystems.WindmillArm;

import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class WindmillArmSubsystem extends SubsystemBase{
    
    private static WindmillArmSubsystem instance;

    private TalonFX armMotor = new TalonFX(0, "null");

    public WindmillArmSubsystem() {

    }

    //get the rotation restriction as a function of the elevator height
    //get the position continuously from the elevatorsubsystem class
    /*
     * if (elevatorheight <= wheel clip threshold) X
     * assume the entire windmill arm is the thickness of its widest point V
    */

    private void configureMotors() {

    }

    @Override
    public void periodic() {

    }

    public static WindmillArmSubsystem getInstance() {
        if (instance == null) {
            instance = new WindmillArmSubsystem();
        }
        return instance;
    }
}
