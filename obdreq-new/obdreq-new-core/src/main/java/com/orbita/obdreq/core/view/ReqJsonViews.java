package com.orbita.obdreq.core.view;

public class ReqJsonViews {

    public interface Public {}

    public interface Private extends Public {}

    public interface Admin extends Private {}

    public interface Root extends Admin {}

}
