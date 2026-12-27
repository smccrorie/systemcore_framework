package org.wildstang.po27.subsystem.targeting;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Translation2d;

public class WsPolygonZone {

    private Translation2d[] zone;

    public WsPolygonZone(Translation2d[] initialZone){
        this.zone = initialZone;
    }

    private static boolean isInLine(Translation2d point, Translation2d start, Translation2d finish) {
        double cross =
                (finish.getX() - start.getX()) * (point.getY() - start.getY()) 
                    - (finish.getY() - start.getY()) * (point.getX() - start.getX());
        return cross >= 0;
    }

    /**
     * determines if a point is in a zone, where the zone is defined by
     * an array of points in COUNTERclockwise order
     * @param zone the COUNTERclockwise list of vertices to determine a zone
     * @param point the point to determine if it's in the zone
     * @return true if point is in the zone
     * Once again, the list of translations must be COUNTERclockwise
     */
    public boolean isInZone(Translation2d point){
        if (zone.length < 3) return false;
        for (int i = 0; i < zone.length; i++) {
            Translation2d a = zone[i];
            Translation2d b = zone[(i + 1) % zone.length];

            if (!isInLine(point, a, b)) return false;
        }
        return true;
    }
    /**
     * determines if a point is in a zone, where the zone is defined by
     * an array of points in COUNTERclockwise order
     * @param zone the COUNTERclockwise list of vertices to determine a zone
     * @param point the point to determine if it's in the zone
     * @return true if point is in the zone
     * Once again, the list of translations must be COUNTERclockwise
     */
    public boolean isInZone(Pose2d point){
        return isInZone(point.getTranslation());
    }
    
    
}
