package com.daqem.knot.test;

import com.daqem.knot.Knot;
import com.daqem.knot.test.command.DoubleArgumentProbe;
import com.daqem.knot.test.event.ChangesProbe;
import com.daqem.knot.test.event.DataProbe;
import com.daqem.knot.test.event.TransferProbe;
import com.daqem.knot.test.command.TestCommands;
import com.daqem.knot.test.command.TestPermissionCommands;
import com.daqem.knot.test.event.ServerTickEvent;
import com.daqem.knot.test.event.TestEventTracker;
import com.daqem.knot.test.network.TestNetworking;
import com.daqem.knot.test.registry.*;

public class Test {

    public static final String MOD_ID = "knot_test";

    public static final Knot API = new Knot(MOD_ID);

    public static void init() {
        TestNetworking.init();
        ServerTickEvent.registerEvent();
        TestEventTracker.register();
        ChangesProbe.register();
        DataProbe.register();
        TransferProbe.register();
        DoubleArgumentProbe.register();
        com.daqem.knot.test.event.TranslationProbe.register();
        TestCommands.register();
        TestPermissionCommands.register();
        TestRegistries.init();
    }
}
