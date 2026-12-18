package com.berlindepartures.model;

public abstract class TransportMode {

    public abstract String getName();

    public abstract String getSymbol();

    public String label(String lineName) {
        return "[" + getSymbol() + "] " + lineName;
    }

    public static TransportMode fromProduct(String product) {
        if (product == null) {
            return null;
        }
        if (product.equals("subway")) {
            return new UBahn();
        } else if (product.equals("suburban")) {
            return new SBahn();
        } else if (product.equals("tram")) {
            return new Tram();
        } else if (product.equals("bus")) {
            return new Bus();
        } else {
            return null;
        }
    }
}