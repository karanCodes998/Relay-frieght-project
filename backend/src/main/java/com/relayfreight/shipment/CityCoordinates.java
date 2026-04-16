package com.relayfreight.shipment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CityCoordinates {

    public static final Map<String, double[]> CITIES = new LinkedHashMap<>();

    static {
        CITIES.put("Delhi",       new double[]{28.6139, 77.2090});
        CITIES.put("Agra",        new double[]{27.1767, 78.0081});
        CITIES.put("Gwalior",     new double[]{26.2183, 78.1828});
        CITIES.put("Bhopal",      new double[]{23.2599, 77.4126});
        CITIES.put("Nagpur",      new double[]{21.1458, 79.0882});
        CITIES.put("Hyderabad",   new double[]{17.3850, 78.4867});
        CITIES.put("Mumbai",      new double[]{19.0760, 72.8777});
        CITIES.put("Pune",        new double[]{18.5204, 73.8567});
        CITIES.put("Surat",       new double[]{21.1702, 72.8311});
        CITIES.put("Ahmedabad",   new double[]{23.0225, 72.5714});
        CITIES.put("Jaipur",      new double[]{26.9124, 75.7873});
        CITIES.put("Lucknow",     new double[]{26.8467, 80.9462});
        CITIES.put("Kanpur",      new double[]{26.4499, 80.3319});
        CITIES.put("Varanasi",    new double[]{25.3176, 82.9739});
        CITIES.put("Patna",       new double[]{25.5941, 85.1376});
        CITIES.put("Kolkata",     new double[]{22.5726, 88.3639});
        CITIES.put("Chennai",     new double[]{13.0827, 80.2707});
        CITIES.put("Bangalore",   new double[]{12.9716, 77.5946});
        CITIES.put("Coimbatore",  new double[]{11.0168, 76.9558});
        CITIES.put("Kochi",       new double[]{9.9312,  76.2673});
        CITIES.put("Indore",      new double[]{22.7196, 75.8577});
        CITIES.put("Raipur",      new double[]{21.2514, 81.6296});
        CITIES.put("Bhubaneswar", new double[]{20.2961, 85.8245});
        CITIES.put("Vizag",       new double[]{17.6868, 83.2185});
        CITIES.put("Chandigarh",  new double[]{30.7333, 76.7794});
        CITIES.put("Amritsar",    new double[]{31.6340, 74.8723});
        CITIES.put("Jalandhar",   new double[]{31.3260, 75.5762});
        CITIES.put("Ludhiana",    new double[]{30.9010, 75.8573});
        CITIES.put("Jodhpur",     new double[]{26.2389, 73.0243});
        CITIES.put("Udaipur",     new double[]{24.5854, 73.7125});
        CITIES.put("Nashik",      new double[]{19.9975, 73.7898});
        CITIES.put("Vadodara",    new double[]{22.3072, 73.1812});
        CITIES.put("Rajkot",      new double[]{22.3039, 70.8022});
        CITIES.put("Jabalpur",    new double[]{23.1815, 79.9864});
        CITIES.put("Aurangabad",  new double[]{19.8762, 75.3433});
    }

    public static double[] get(String city) {
        return CITIES.get(city);
    }

    public static List<String> allCities() {
        return new ArrayList<>(CITIES.keySet());
    }
}
