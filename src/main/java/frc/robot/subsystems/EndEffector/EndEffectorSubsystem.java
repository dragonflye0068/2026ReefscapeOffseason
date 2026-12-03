package frc.robot.subsystems.EndEffector;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class EndEffectorSubsystem extends SubsystemBase{
    
    private static EndEffectorSubsystem instance;

    public EndEffectorSubsystem() {
        
    }

    @Override
    public void periodic() {

    }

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
