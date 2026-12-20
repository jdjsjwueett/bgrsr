package com.example.autonomous.module;

import java.util.List;

public final class Modules {
    public static final AuraPlus AURA = new AuraPlus();
    public static final AutoTrash TRASH = new AutoTrash();
    public static final PearlPredictor PEARL = new PearlPredictor();
    public static final TargetHud TARGET_HUD = new TargetHud();

    public static final List<Module> ALL = List.of(AURA, TRASH, PEARL, TARGET_HUD);

    private Modules() {}
}
