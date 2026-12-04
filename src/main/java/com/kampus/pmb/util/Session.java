package com.kampus.pmb.util;

import com.kampus.pmb.model.Petugas;

public final class Session {

    private static Petugas petugas;

    private Session() {
    }

    public static void setPetugas(Petugas p) {
        petugas = p;
    }

    public static Petugas getPetugas() {
        return petugas;
    }

    public static void clear() {
        petugas = null;
    }
}
