
package com.campus.emergency.service;

public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public static double calculateDistance(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2) {
        if (!Double.isFinite(latitude1)
                || !Double.isFinite(longitude1)
                || !Double.isFinite(latitude2)
                || !Double.isFinite(longitude2)
                || latitude1 < -90 || latitude1 > 90
                || latitude2 < -90 || latitude2 > 90
                || longitude1 < -180 || longitude1 > 180
                || longitude2 < -180 || longitude2 > 180) {

            throw new IllegalArgumentException("Invalid geographic coordinates.");
        }
        double lat1 = Math.toRadians(latitude1);
        double lon1 = Math.toRadians(longitude1);
        double lat2 = Math.toRadians(latitude2);
        double lon2 = Math.toRadians(longitude2);

        double latitudeDifference = lat2 - lat1;
        double longitudeDifference = lon2 - lon1;

        double a = Math.sin(latitudeDifference / 2)
                * Math.sin(latitudeDifference / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(longitudeDifference / 2)
                * Math.sin(longitudeDifference / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
