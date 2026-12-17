package frc.robot.subsystems.Elevator;

public class ElevatorConstants {

    public static class ElevatorIDs {
        public static final int LEFT_MOTOR_ID = 0;
        public static final int RIGHT_MOTOR_ID = 0;
    }

    public static class ElevatorPositions {
        public static final int L1_MOTOR_ROTATIONS = 20;
        public static final int L2_MOTOR_ROTATIONS = 0;
        public static final int L3_MOTOR_ROTATIONS = 0;
        public static final int L4_MOTOR_ROTATIONS = 0;

        public static final int HIGH_BARGE_ROTATIONS = 0;
        public static final int LOW = 0;
        public static final int STORE = 0;
        //assume cascading elevator. if centre portion is independent the entire state
        //machine needs to be changed
    }
}
