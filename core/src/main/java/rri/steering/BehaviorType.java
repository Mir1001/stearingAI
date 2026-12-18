package rri.steering;

/** Vedenja, ki jih demo ponudi v seznamu. Imena so ista kot v gdx-ai. */
public enum BehaviorType {
    SEEK("Seek", "Seek — pospešek naravnost proti cilju. Cilj sledi miški."),
    FLEE("Flee", "Flee — pospešek stran od cilja. Cilj sledi miški."),
    ARRIVE("Arrive", "Arrive — kot Seek, a upočasni blizu cilja in se ustavi. Cilj sledi miški."),
    PURSUE("Pursue", "Pursue — lovi premikajoč se cilj na predvidenem položaju. Klikni in vleci cilj."),
    EVADE("Evade", "Evade — beži pred predvidenim položajem cilja. Klikni in vleci cilj."),
    WANDER("Wander", "Wander — naključno tava. Zeleni krog in rdeča pika sta notranji cilj vedenja."),
    FACE("Face", "Face — brez premikanja, samo obračanje proti cilju. Cilj sledi miški."),
    LOOK_WHERE_YOU_ARE_GOING("Look Where You Are Going",
            "Look Where You Are Going — gre proti miški, obrat v smer hitrosti pa je postopen. Rumena črta je hitrost, nos trikotnika je smer pogleda."),
    FOLLOW_PATH("Follow Path", "Follow Path — sledi zaprti poti. Rumena pika je točka, ki jo agent trenutno lovi."),
    FLOCKING("Flocking", "Flocking — ločenost, poravnava in kohezija, plus Arrive proti miški."),
    COLLISION_AVOIDANCE("Collision Avoidance",
            "Collision Avoidance — skupine vozijo druga proti drugi in se izognejo trku, nato obrnejo."),
    INTERPOSE("Interpose", "Interpose — moder agent se postavi med dva oranžna. Klikni in vleci bližnji cilj.");

    public final String label;
    public final String help;

    BehaviorType(String label, String help) {
        this.label = label;
        this.help = help;
    }
}
