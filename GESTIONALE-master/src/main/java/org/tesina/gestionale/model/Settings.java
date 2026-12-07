package org.tesina.gestionale.model;

public class Settings {
    private double k = 1.0;               // urgency boost in S = 1 + K*U
    private double defaultFido = 5000.0;  // credit limit given to new clients
    private boolean fidoMigrated = false;

    public double getK() { return k; }
    public void setK(double k) { this.k = k; }

    public double getDefaultFido() { return defaultFido; }
    public void setDefaultFido(double defaultFido) { this.defaultFido = defaultFido; }

    public boolean isFidoMigrated() { return fidoMigrated; }
    public void setFidoMigrated(boolean fidoMigrated) { this.fidoMigrated = fidoMigrated; }
}