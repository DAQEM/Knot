package com.daqem.knot.test;

import com.daqem.knot.Knot;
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
        com.daqem.knot.test.event.ChangesProbe.register();
        com.daqem.knot.test.event.DataProbe.register();
        com.daqem.knot.test.event.TransferProbe.register();
        TestCommands.register();
        TestPermissionCommands.register();
        TestRegistries.init();
    }
}
