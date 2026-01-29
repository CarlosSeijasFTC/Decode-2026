package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.DevicesForCompetitionMotors;

@TeleOp(name = "Aaron Test")
public class LiftTest extends OpMode {
    DevicesForCompetitionMotors hw = new DevicesForCompetitionMotors();

    int hola = 0;
    boolean wasA1 = false;

    @Override
    public void init(){
        hw.init(hardwareMap);
    }

    @Override
    public void loop(){
        if (gamepad1.a && !wasA1){
            hola++;
        }
        if (hola % 2 == 0){
            hw.motor1.setPower(0);
            hw.motor2.setPower(0);
        }
        if(hola % 2 ==1){
            hw.motor1.setPower(1);
            hw.motor2.setPower(-1);
        }

        wasA1 = gamepad1.a;
    }
}
