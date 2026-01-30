package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.DevicesForCompetition;
import org.firstinspires.ftc.teamcode.mechanisms.Odometry;

@TeleOp(name = "Super Duper Fascinating TeleOp of Team 26725 (Cathedral Mechanicus)")
public class Tele extends OpMode {

    boolean endRumble = false;
    DevicesForCompetition hw = new DevicesForCompetition();
    Odometry odo = new Odometry();
    boolean wasRB1;
    boolean wasLB1;
    boolean wasRSB1;
    boolean wasA2;
    boolean wasB2;
    boolean wasRB2;
    boolean wasLB2;
    boolean wasA1;
    boolean wasRSB2;
    boolean wasLSB2;
    boolean wasX2;
    boolean wasY2;

    public double maxPower = 1.0;
    public double maxSpeed = 1.0;

    int testShooting = 0;

    int stick= 0;

    int shooting = 0;

    int ramp =0;

    int intake = 0;
    int belt = 0;
    int tracking =0;
    double prevRunTime = 0;
    double prevXHusky = 0;
    double currentXHusky = 0;

    @Override
    public void init(){

        hw.init(hardwareMap);
        telemetry.addData("status", "init done! Hardware Mapped");
        odo.resetOdometry();
    }

    @Override
    public void start(){
        telemetry.clearAll();
        resetRuntime();
    }

    @Override
    public void loop(){
        odo.updatePosition(hw.getLeftEncTicks(), hw.getRightEncTicks(), hw.getNormalEncTicks(), hw.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
        maxPower = 1;
        HuskyLens.Block[] tags = hw.lens.blocks();
        telemetry.addData("status", "loop started! Good Luck");

        telemetry.addData("Time Elapsed", getRuntime());

        telemetry.addData("detected tags", tags.length);

        if(tags.length > 0){
            currentXHusky = tags[0].x;
        }




        if (gamepad1.right_bumper){
            drive(gamepad1.left_stick_x, -gamepad1.left_stick_y, gamepad1.right_stick_x);
            telemetry.addData("Drive Mode", "Bot Relative");
        }else {
            driveFieldPerspective(gamepad1.left_stick_x, -gamepad1.left_stick_y, gamepad1.right_stick_x);
            telemetry.addData("Drive Mode", "Field Relative");
        }
        if (gamepad1.right_stick_button && !wasRSB1){
            hw.imu.resetYaw();
            odo.setAngle(0);
             
        }

        if(gamepad1.left_bumper){
            maxSpeed = 0.5;
            telemetry.addData("Speed", "slow");
        }else {
            maxSpeed = 1;
            telemetry.addData("Speed", "normal");
        }

        if(gamepad2.a && !wasA2){
            intake ++;
        }
        if(gamepad2.b && !wasB2){
            belt ++;
        }
        if(gamepad2.x && !wasX2){
            ramp ++;
        }
        if (gamepad2.y && !wasY2){
            stick ++;
        }



        if(gamepad2.right_bumper && !wasRB2){
            shooting ++;
        }
        if(gamepad2.left_bumper && !wasLB2){
            shooting = 0;
        }



        hw.intake(intake);
        hw.belt(belt);
        hw.shoot(shooting);
        hw.ramp(ramp);
        hw.stick(stick);



        telemetry.addData("x", odo.getX());
        telemetry.addData("y", odo.getY());
        telemetry.addData("odo angle", odo.getAngle());
        telemetry.addData("imu angle", hw.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));

        for (int i =0; i < tags.length; i++){
            if(tags[i].id == 1){
                telemetry.addData("detected color red", "found");
            }
            else {
                telemetry.addData("detected color red", "not found");
            }
            if (tags[i].id == 2){
                telemetry.addData("detected color blue", "found");
            }
            else {
                telemetry.addData("detected color blue", "not found");
            }

            telemetry.addData("block position and id", tags[i].toString());


        }

        if (gamepad1.a && !wasA1){
            tracking ++;
        }

        if (tracking % 2 == 1){
            if (tags.length > 0){
                pointToTarget(160,currentXHusky,5,getRuntime(),prevRunTime,prevXHusky);
            }
        }

        /*
        if(gamepad1.a && !wasA1){
            moveToPosition(0,0,0,5,5,1000);
        }*/


         if(getRuntime() > 85 && !endRumble){
            gamepad1.rumbleBlips(3);
            gamepad2.rumbleBlips(3);
            endRumble = true;
            telemetry.addLine("Game About to Finish!");
        }
         wasA1 = gamepad1.a;
        wasRB1 = gamepad1.right_bumper;
        wasLB1 = gamepad1.left_bumper;
        wasRSB1 = gamepad1.right_stick_button;
        wasA2 = gamepad2.a;
        wasB2 = gamepad2.b;
        wasRB2 = gamepad2.right_bumper;
        wasLB2 = gamepad2.left_bumper;
        wasRSB2 = gamepad2.right_stick_button;
        wasLSB2 = gamepad2.left_stick_button;
        wasX2 = gamepad2.x;
        wasY2 = gamepad2.y;
        prevRunTime = getRuntime();
    }

    @Override
    public void stop(){
        telemetry.clearAll();
        telemetry.addData("status", "stopped");
    }
    public void drive(double x, double y, double r){

        y= y * 1.2;

        double frontRightPower = -x + y - r;
        double frontLeftPower = x + y + r;
        double backRightPower = x + y - r;
        double backLeftPower = -x + y + r;


        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));

        hw.setFrontRightSpeed(maxSpeed * (frontRightPower/maxPower));
        hw.setFrontLeftSpeed(maxSpeed * (frontLeftPower/maxPower));
        hw.setBackRightSpeed(maxSpeed * (backRightPower/maxPower));
        hw.setBackLeftSpeed(maxSpeed * (backLeftPower/maxPower));
    }



    public void driveFieldPerspective(double x, double y, double r){
        double angle = hw.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        angle = AngleUnit.normalizeRadians(angle);
        double newX = x*Math.cos(-angle) - y*Math.sin(-angle);
        double newY = x*Math.sin(-angle) + y*Math.cos(-angle);

        drive(newX,newY, r);
    }
    public void moveToPosition(double targetX, double targetY, double targetAngle, double MOE, double angleMOE, double maxTime){
        ElapsedTime timer = new ElapsedTime();
        double xError = 200, yError = 200, angleError = 200;
        double previousTime = 0;
        double previousX = 0;
        double previousY = 0;
        double previousTheta = 0;
        while(timer.milliseconds() <= maxTime && (Math.abs(xError) >= MOE || Math.abs(yError) >= MOE || Math.abs(angleError) >= angleMOE)){
            odo.updatePosition(hw.getLeftEncTicks(), hw.getRightEncTicks(), hw.getNormalEncTicks(), hw.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
            double k_P = 0.05; //Tune this coefficient
            double currentTime = timer.milliseconds();
            xError = targetX - odo.getX();
            yError = targetY - odo.getY();
            angleError = odo.normalizeAngle(targetAngle - odo.getAngle());

            double xP = k_P * xError;
            double yP = k_P * yError;
            double thetaP = k_P * angleError;

            double xD = calculateD(xError, previousX, currentTime, previousTime);
            double yD = calculateD(yError, previousY, currentTime, previousTime);
            double thetaD = calculateD(angleError, previousTheta, currentTime, previousTime);

            double xPow = xP + xD;
            double yPow = yP + yD;
            double anglePow = thetaP + thetaD;

            driveFieldPerspective(xPow, yPow, anglePow);

            previousX = xError;
            previousY = yError;
            previousTheta = angleError;
            previousTime = currentTime;

        }
    }
    public double calculateD(double curr_error, double prev_error, double curr_time, double prev_time){   //Just a function for differentiation

        double k_d = 0.12;
        double error_diff = curr_error - prev_error;
        double time_diff = curr_time - prev_time;

        double errorByTime = error_diff / time_diff;
        double d = k_d * errorByTime;

        return d;
    }
    public void pointToTarget (double targetX, double currentX, double xMOE, double runTime, double previousRunTime, double previousX){
        double xError = 400;
            double k_P = 0.07;

            xError = targetX - currentX;

            double anglePotential = k_P * xError;

            double angleD = calculateD(xError, previousX, runTime, previousRunTime);

            double totalPower = anglePotential + angleD;

            if (Math.abs(xError) >= xMOE ) {
                driveFieldPerspective(gamepad1.left_stick_x, -gamepad1.left_stick_y, totalPower);
            }
            previousX = xError;
    }
}
//Carlos Seijas, FTC Team 26725 - Cathedral Mechanicus, 2025-2026 Season Decode