package com.orbita.satellite.core.view;

public class SatelliteJsonViews {

    public interface Public {
    }

    public interface Private extends Public {
    }

    public interface Admin extends Private {
    }

    public interface Root extends Admin {
    }

}
