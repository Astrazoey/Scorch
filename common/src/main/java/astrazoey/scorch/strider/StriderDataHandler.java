package astrazoey.scorch.strider;

import astrazoey.scorch.network.StriderDataS2CPayload;

public class StriderDataHandler {
    public static void handle(StriderDataS2CPayload payload) {
        StriderClientCache.update(payload.uuid(), payload.hasHair(), payload.hairStyle());
    }
}
