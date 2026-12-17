// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OperatorConstants;
import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.Elevator.ElevatorSubsystem;
import frc.robot.subsystems.Elevator.ElevatorSubsystem.ElevatorStates;
import frc.robot.subsystems.WindmillArm.WindmillArmSubsystem;
import frc.robot.subsystems.WindmillArm.WindmillArmSubsystem.WindmillArmStates;
import frc.robot.subsystems.swerve.CommandSwerveDrivetrain;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;

/**
 * This class is where the bulk of the robot should be declared. Since Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of the robot (including
 * subsystems, commands, and trigger mappings) should be declared here.
 */
public class RobotContainer {
  // The robot's subsystems and commands are defined here...
  //private final ExampleSubsystem m_exampleSubsystem = new ExampleSubsystem();
  private final CommandSwerveDrivetrain m_Drivetrain = TunerConstants.createDrivetrain();

  private ElevatorSubsystem elevatorSubsystem = ElevatorSubsystem.getInstance();
  private WindmillArmSubsystem windmillArmSubsystem = WindmillArmSubsystem.getInstance();

  // Replace with CommandPS4Controller or CommandJoystick if needed
  private final CommandXboxController m_Operator = new CommandXboxController(OperatorConstants.kOperatorControllerPort);
  private final CommandXboxController m_Driver = new CommandXboxController(OperatorConstants.kDriverControllerPort);

  //beziers
  private final BezierCurve driveBezier = new BezierCurve();
  private final BezierCurve rotateBezier = new BezierCurve();

  private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
            .withDeadband(/*MaxSpeed*/ 3 * 0.1).withRotationalDeadband(/*MaxAngularRate*/ 3 * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage); 

  /** The container for the robot. Contains subsystems, OI devices, and commands. */
  public RobotContainer() {
    // Configure the trigger bindings
    configureBindings();
  }

  /**
   * Use this method to define your trigger->command mappings. Triggers can be created via the
   * {@link Trigger#Trigger(java.util.function.BooleanSupplier)} constructor with an arbitrary
   * predicate, or via the named factories in {@link
   * edu.wpi.first.wpilibj2.command.button.CommandGenericHID}'s subclasses for {@link
   * CommandXboxController Xbox}/{@link edu.wpi.first.wpilibj2.command.button.CommandPS4Controller
   * PS4} controllers or {@link edu.wpi.first.wpilibj2.command.button.CommandJoystick Flight
   * joysticks}.
   */
  private void configureBindings() {

    //create drivetrain - ask someone else how to do this
    //there's way too many strings attached
    m_Drivetrain.setDefaultCommand(
            // Drivetrain will execute this command periodically
            m_Drivetrain.applyRequest(() ->
                drive.withVelocityX(-driveBezier.getOutput(m_Driver.getLeftY())  * 3/*MaxSpeed*/) // Drive forward with negative Y (forward)
                    .withVelocityY(-driveBezier.getOutput(m_Driver.getLeftX()) * 3/*MaxSpeed*/) // Drive left with negative X (left)
                    .withRotationalRate(-rotateBezier.getOutput(m_Driver.getRightX()) * 3/*MaxAngularRate*/) // Drive counterclockwise with negative X (left)
            )
        );
        //unable to drive. pay attention to bezier curve because there's actually nothing in it.

    m_Driver.leftBumper()
      .onTrue(elevatorSubsystem.updatePIDs());
    // m_Driver.leftTrigger()
    //   .onTrue(elevatorSubsystem.setStateTestCommand(5))
    //   .onFalse(elevatorSubsystem.setStateCommand(ElevatorStates.STORE));
    m_Driver.povDown().onTrue(elevatorSubsystem.setStateCommand(ElevatorStates.STORE));
    m_Driver.povUp().onTrue(elevatorSubsystem.setStateCommand(ElevatorStates.TESTING));

    m_Driver.povLeft().onTrue(windmillArmSubsystem.setStateCommand(WindmillArmStates.DOWN));
    m_Driver.povRight().onTrue(windmillArmSubsystem.setStateCommand(WindmillArmStates.SCORING_POS));
  }

  /**
   * Use this to pass the autonomous command to the main {@link Robot} class.
   *
   * @return the command to run in autonomous
   */
  public Command getAutonomousCommand() {
    // An example command will be run in autonomous
    return null;
  }
}
