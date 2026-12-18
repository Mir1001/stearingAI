# Steering — gdx-ai

Predstavitveni primer [gdx-ai](https://github.com/libgdx/gdx-ai) steering vedenj v [LibGDX](https://libgdx.com/). Isto jedro teče kot namizno okno in v brskalniku. Na desni je seznam dvanajstih vedenj iz scene2d dela uradnega testa; Box2D, Bullet, formacije in skrivalnice niso vključene.

Ko je stran objavljena, demo teče na [https://mir1001.github.io/stearingAI/](https://mir1001.github.io/stearingAI/).

## Upravljanje

Seznam na desni preklaplja vedenje. Iste izbire so na tipkah **1–9** in **0** (0 je Flocking). **↑** in **↓** gresta po seznamu, tudi do Collision Avoidance in Interpose, ki nimata svoje številke.

Pri Seek, Flee, Arrive, Face, Look Where You Are Going in Flocking cilj sledi miški. Pri Pursue, Evade in Interpose cilj primeš in povlečeš.

## Vedenja

1. **Seek.** Agent pospešuje naravnost proti cilju.
2. **Flee.** Agent pospešuje stran od cilja in se ovija čez rob polja.
3. **Arrive.** Kot Seek, le da pred ciljem upočasni in se ustavi.
4. **Pursue.** Lovilec meri na predvideni položaj tavačega cilja, ne na mesto, kjer je cilj zdaj.
5. **Evade.** Beg pred predvidenim položajem cilja.
6. **Wander.** Naključno tavanje. Zeleni krog in rdeča pika sta notranji cilj vedenja, ne miška.
7. **Face.** Agent se ne premika, samo obrača nos proti cilju.
8. **Look Where You Are Going.** Agent gre proti miški, pogled pa hitrosti sledi z zamikom. Rumena črta je smer hitrosti, nos trikotnika je smer pogleda.
9. **Follow Path.** Agent sledi zaprtemu pravokotniku. Rumena pika je točka na poti, ki jo trenutno lovi.
10. **Flocking.** Jata z ločenostjo, poravnavo in kohezijo, ki jo Arrive vleče proti miški. Agenti se ob cilju držijo narazen.
11. **Collision Avoidance.** Vozila vozijo drugo proti drugemu, se izognejo trku in na drugi strani obrnejo. Pri čelnem srečanju se razidejo v desno, da se ne ustavijo nos ob nos.
12. **Interpose.** Moder agent se postavi na sredino med dva oranžna, ki tavata.

Ozadje je belo, da je primer berljiv na projektorju.

## Zagon

Potreben je JDK 17.

Namizno okno:

```shell
./gradlew desktop:run
```

Isti primer v brskalniku, na [http://localhost:8091/](http://localhost:8091/):

```shell
./gradlew web
```

## Objava na GitHub Pages

Ob vsakem potisku na `main` potek v `.github/workflows/pages.yml` zgradi brskalniški primer in ga objavi.

Enkrat v repozitoriju odpri **Settings → Pages → Build and deployment** in pri **Source** izberi **GitHub Actions**. Naslednji potisk na `main` (ali ročni zagon poteka) potem postavi demo na [https://mir1001.github.io/stearingAI/](https://mir1001.github.io/stearingAI/).
