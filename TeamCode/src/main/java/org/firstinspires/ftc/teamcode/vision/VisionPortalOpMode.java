
package org.firstinspires.ftc.teamcode.vision;

import android.util.Size;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "AprilTag Vision Portal", group = "Vision")
public class VisionPortalOpMode extends LinearOpMode {

    private AprilTagProcessor myAprilTagProcessor;
    private VisionPortal myVisionPortal;

    @Override
    public void runOpMode() {
        // Initialize the vision setup
        initAprilTagVision();

        telemetry.addData("Status", "Vision Initialized. Check Camera Stream before pressing Play.");
        telemetry.update();

        // Wait for the driver to press PLAY
        waitForStart();

        // Since setAutoStopLiveView(true) is used in the builder, the HDMI/Driver Station
        // camera preview automatically turns off when the match starts to save CPU/battery,
        // unless you manually keep it open or re-enable it.

        while (opModeIsActive()) {
            displayAprilTagTelemetry();
            telemetry.update();

            // Pace the loop to avoid flooding CPU and telemetry
            sleep(20);
        }

        // Cleanly close the camera portal when the OpMode stops
        if (myVisionPortal != null) {
            myVisionPortal.close();
        }
    }

    /**
     * Configures the AprilTagProcessor and VisionPortal using the Builder pattern.
     */
    private void initAprilTagVision() {
        // 1. Build the AprilTagProcessor first
        myAprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawAxes(true)            // Draws X/Y/Z axes on the tag in the live view
                .setDrawCubeProjection(false) // Set to true if you want a 3D box drawn on the tag
                .setDrawTagOutline(true)      // Outlines detected tags in the preview
                .build();

        // 2. Build the VisionPortal with your Logitech C270 settings
        myVisionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(myAprilTagProcessor)
                .setCameraResolution(new Size(640, 480))
                .setStreamFormat(VisionPortal.StreamFormat.YUY2) // Optimal for C270 at 640x480
                .enableLiveView(true)         // Explicitly replaced deprecated enableCameraMonitoring
                .setAutoStopLiveView(true)    // Stops live stream when match starts to save CPU
                .build();
    }

    /**
     * Pulls current detections and formats them clearly for the Driver Hub screen.
     */
    private void displayAprilTagTelemetry() {
        List<AprilTagDetection> currentDetections = myAprilTagProcessor.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        for (AprilTagDetection detection : currentDetections) {
            if (detection.metadata != null) {
                telemetry.addLine(String.format("\n==== (ID %d) %s", detection.id, detection.metadata.name));
                telemetry.addLine(String.format("XYZ %6.1f %6.1f %6.1f  (inch)",
                        detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                telemetry.addLine(String.format("PRY %6.1f %6.1f %6.1f  (deg)",
                        detection.ftcPose.pitch, detection.ftcPose.roll, detection.ftcPose.yaw));
                telemetry.addLine(String.format("RBE %6.1f %6.1f %6.1f  (inch, deg, deg)",
                        detection.ftcPose.range, detection.ftcPose.bearing, detection.ftcPose.elevation));
            } 
            else {
                telemetry.addLine(String.format("\n==== (ID %d) Unknown", detection.id));
                telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", detection.center.x, detection.center.y));
            }
        }
    }
}



