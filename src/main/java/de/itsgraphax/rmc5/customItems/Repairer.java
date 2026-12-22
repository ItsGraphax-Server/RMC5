package de.itsgraphax.rmc5.customItems;

import de.itsgraphax.grphxLib.citems.Citem;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class Repairer extends Citem {
    public Repairer() {
        super(rmc.ns.itemRepairer());
    }
}
