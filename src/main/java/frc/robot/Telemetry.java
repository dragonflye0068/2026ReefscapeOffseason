package frc.robot;

import org.littletonrobotics.junction.Logger;

import frc.robot.subsystems.Elevator.ElevatorSubsystem;
import frc.robot.subsystems.EndEffector.EndEffectorSubsystem;
import frc.robot.subsystems.Intake.IntakeSubsystem;
import frc.robot.subsystems.VisionObselete.VisionSubsystem;
import frc.robot.subsystems.WindmillArm.WindmillArmSubsystem;

public class Telemetry {
    
    /*
     * make methods static
     * get instance from each method
     * have master update method
     * each group has own update method
     * in robot.java, public void robotPeriodic update these
     */

    private static ElevatorSubsystem logElevatorSubsystem = ElevatorSubsystem.getInstance();
    private static EndEffectorSubsystem logEffectorSubsystem = EndEffectorSubsystem.getInstance();
    private static IntakeSubsystem logIntakeSubsystem = IntakeSubsystem.getInstance();
    //private static VisionSubsystem logVisionSubsystem;
    private static WindmillArmSubsystem logWindmillArmSubsystem = WindmillArmSubsystem.getInstance();

    public static void publishElevatorLogs() {
        Logger.recordOutput("/Subsystem/Elevator/Name", logElevatorSubsystem.getName());
        Logger.recordOutput("/Subsystem/Elevator/MotorPositionRotations", logElevatorSubsystem.getPosition());
        Logger.recordOutput("/Subsystem/Elevator/MotorVelocityRadiansSecond", logElevatorSubsystem.getVelocity());
        Logger.recordOutput("/Subsystem/Elevator/MotorSupplyCurrentAmps", logElevatorSubsystem.getSupplyCurrent());
        Logger.recordOutput("/Subsystem/Elevator/MotorSetpoint", logElevatorSubsystem.getSetpoint());
        Logger.recordOutput("/Subsystem/Elevator/LeaderVoltage", logWindmillArmSubsystem.getVoltages().firstValue());
        Logger.recordOutput("/Subsystem/Elevator/FollowerVoltage", logWindmillArmSubsystem.getVoltages().secondValue());
        Logger.recordOutput("/Subsystem/Elevator/State", logWindmillArmSubsystem.getState());
    }

    public static void publishEndEffectorLogs() {

    }

    public static void publishIntakeLogs() {

    }

    public static void publishWindmillArmLogs() {
        Logger.recordOutput("/Subsystem/WindmillArm/Name", logWindmillArmSubsystem.getName());
        Logger.recordOutput("/Subsystem/WindmillArm/MotorPositionRotations", logWindmillArmSubsystem.getPosition());
        Logger.recordOutput("/Subsystem/WindmillArm/MotorVelocityRadiansSecond", logWindmillArmSubsystem.getVelocity());
        Logger.recordOutput("/Subsystem/WindmillArm/MotorSupplyCurrentAmps", logWindmillArmSubsystem.getSupplyCurrent());
        Logger.recordOutput("/Subsystem/WindmillArm/MotorSetpoint", logWindmillArmSubsystem.getSetpoint());
        Logger.recordOutput("/Subsystem/WindmillArm/LeaderVoltage", logWindmillArmSubsystem.getVoltages().firstValue());
        Logger.recordOutput("/Subsystem/WindmillArm/FollowerVoltage", logWindmillArmSubsystem.getVoltages().secondValue());
        Logger.recordOutput("/Subsystem/WindmillArm/State", logWindmillArmSubsystem.getState());
    }

}
