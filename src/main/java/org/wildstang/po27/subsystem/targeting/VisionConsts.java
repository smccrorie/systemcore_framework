package org.wildstang.po27.subsystem.targeting;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;

import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;

public class VisionConsts {

    public static final Matrix<N3, N1> standardDeviations = VecBuilder.fill(0.1, 0.1, 10.0); 

    public static final Translation2d exampleTranslation = new Translation2d(2.0, 1.5);
    public static final Distance exampleDistance = Inches.of(150);
    public static final Angle exampleAngle = Degrees.of(90);
    //note: these points must be going COUNTERclockwise
    public static final WsPolygonZone exampleZone = new WsPolygonZone(new Translation2d[]{
            new Translation2d(0.0, 0.0),
            new Translation2d(0.0, 2.0),
            new Translation2d(2.0, 2.0),
            new Translation2d(2.0, 0.0)});

}