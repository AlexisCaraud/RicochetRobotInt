package ricochetRobot.Deplacements;

import ricochetRobot.Constants;

public class Deplacement {
    int robot;
    Constants.Direction direction;

    public Deplacement(int robot, Constants.Direction direction){
        this.direction = direction;
        this.robot = robot;

    }

    public Constants.Direction getDirection() {
        return direction;
    }

    public int getRobot() {
        return robot;
    }
}
