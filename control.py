#!/usr/bin/env python3
# Holloway Engine
# Copyright (C) 2026 Ilúvatar
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.

import json, sys, time, pathlib, subprocess, urllib.request
D = pathlib.Path(__file__).resolve().parent; GAME = pathlib.Path((D / "build/game_path").read_text().strip()); N = GAME / "holloway/numbers_1914.txt"; TAG = {l.split()[0]: int(l.split()[1]) for l in N.read_text().splitlines()} if N.exists() else {}
def ask(*q):
    r = urllib.request.urlopen(urllib.request.Request("http://127.0.0.1:47114/", "\n".join(q).encode()), timeout=60).read().decode().split("\n")[:len(q)]; return r if len(q) > 1 else r[0]
C = lambda n, q: f"CFG.game.getCiv({n}).{q}"; Pr = lambda n, q: f"CFG.game.getProvince({n}).{q}"
def cid(c): return int(c) if str(c).isdigit() else TAG[str(c).upper()]
def me(): return int(ask("CFG.game.getPlayer(0).getCivID()"))
def wait(q, want, s=40):
    e = time.time() + s
    while time.time() < e:
        try:
            r = ask(q)
            if r in want: return r
        except OSError: pass
        time.sleep(.15)
    raise RuntimeError(f"timed out waiting for {q}; now {ask(q)}")
def launch(): subprocess.Popen([str(D / "run.sh"), "test"], cwd=D, stdout=open(D / "build/test.log", "w"), stderr=subprocess.STDOUT); time.sleep(2); wait("CFG.menuManager.getInMainMenu()", ["true"], 60); return "game is at the main menu"
def new_game(country): ask(f"CFG.game.getPlayer(0).setCivID({cid(country)})", "Menu_CreateNewGame.newGame()"); wait("CFG.menuManager.getInGameView()", ["true"]); return status()
def status():
    n = me(); v = ask("Game_Calendar.getCurrentDate()", "CFG.gameAction.getActiveTurnState()", C(n, "getCivName()"), C(n, "getMoney()"), C(n, "iBudget"), C(n, "getNumOfProvinces()"), C(n, "getNumOfUnits()"), C(n, "getMovePoints()"), C(n, "getDiplomacyPoints()"), C(n, "getEventsToRunSize()")); return dict(zip("date state country money income provinces units movement_points diplomacy_points events_waiting".split(), v), id=n)
def country(who):
    n = cid(who); v = ask(C(n, "getCivName()"), C(n, "civGameData.leaderData.getName()"), C(n, "getMoney()"), C(n, "iBudget"), C(n, "iIncomeTaxation"), C(n, "iIncomeProduction"), C(n, "getNumOfProvinces()"), C(n, "getNumOfUnits()"), C(n, "getCapitalProvinceID()")); return dict(zip("name leader money income tax production provinces units capital".split(), v), id=n, at_war_with_you=ask(f"CFG.game.getCivsAtWar({n},{me()})"))
def provinces(who, limit=40):
    n = cid(who); k = min(int(ask(C(n, "getNumOfProvinces()"))), int(limit)); ids = ask(*[C(n, f"getProvinceID({i})") for i in range(k)]) if k > 1 else [ask(C(n, "getProvinceID(0)"))]; out = []
    for i in ids: v = ask(Pr(i, "getName()"), Pr(i, "getEconomy()"), Pr(i, "getPopulationData().getPopulation()"), Pr(i, "getArmy(0)")); out.append(dict(zip("name economy population army".split(), v), id=int(i)))
    return out
def neighbours(province): k = int(ask(Pr(province, "getNeighboringProvincesSize()"))); return [dict(id=int(i), owner=ask(C(ask(Pr(i, "getCivID()")), "getCivName()"))) for i in [ask(Pr(province, f"getNeighboringProvinces({j})")) for j in range(k)]]
def events():

    if ask("CFG.menuManager.getVisibleInGame_Event()") != "true": return []
    e = ask("Menu_InGame_Event.EVENT_ID"); E = f"CFG.eventsManager.getEvent({e})"; return [dict(event=int(e), title=ask(E + ".getEventName()"), choices=[ask(E + f".lDecisions.get({j}).sTitle") for j in range(int(ask(E + ".lDecisions.size()")))])]
def answer_event(event, choice):
    now = events()
    if not now or now[0]["event"] != int(event): raise RuntimeError(f"that event is not open; open now: {now}")
    if not 0 <= int(choice) < len(now[0]["choices"]): raise RuntimeError("no such choice")
    n = me(); E = f"CFG.eventsManager.getEvent({event})"; t = ask(E + ".getEventTag()"); before = ask(C(n, "getMoney()")); ask(C(n, f"addEvent_DecisionTaken({t}_{choice})"), E + f".lDecisions.get({choice}).executeDecision()", "CFG.menuManager.setVisibleInGame_Event(false)", C(n, "runNextEvent()")); return dict(chosen=now[0]["choices"][int(choice)], money_before=before, money_after=ask(C(n, "getMoney()")), next_event=events())
def recruit(province, amount): return ask(C(me(), f"recruitArmy({province},{amount})"))
def move(frm, to, amount): return ask(C(me(), f"newMove({frm},{to},{amount},false)"))
def declare_war(target): return ask(f"CFG.game.declareWar({me()},{cid(target)},false)")
def improve_relations(target): return ask(f"DiplomacyManager.improveRelation({me()},{cid(target)})")
def next_turn(turns=1):

    for k in range(int(turns)):
        if ev := events(): return dict(stopped_for_event=ev, turns_done=k, **status())
        ask("CFG.gameAction.tryToTakeNexTurn()"); e = time.time() + 45; started = False
        while True:
            s = ask("CFG.gameAction.getActiveTurnState()"); started = started or s != "INPUT_ORDERS"
            if s == "INPUT_ORDERS" and (started or time.time() > e - 44): break
            if s == "TURN_ACTIONS" or s == "LOADING_NEXT_TURN" and ask("CFG.gameAction.turnNewTurn.isAlive()") == "false": ask("CFG.gameAction.nextTurn()")
            if time.time() > e: raise RuntimeError("turn did not finish, state " + s)
            time.sleep(.03)
    return dict(turns_done=int(turns), stopped_for_event=events(), **status())
def screenshot(): return dict(size=ask("SHOT"), file=str(D / "build/shot.png"))
def click(x, y):

    N = "Start.self"; ask(N + f".touchDown({x},{y},0,0)"); time.sleep(.12); r = ask(N + f".touchUp({x},{y},0,0)"); time.sleep(.25); return r
def raw(line): return ask(line)
T = dict(launch=(launch, "Start the game in agent mode", {}), new_game=(new_game, "Start 1914 as a country, e.g. FRA, GER, OTT", dict(country="string")), status=(status, "Your date, money, income, land and waiting events", {}), country=(country, "Facts about any country by code or number", dict(who="string")), provinces=(provinces, "Provinces of a country", dict(who="string", limit="integer?")), neighbours=(neighbours, "Provinces next to a province", dict(province="integer")), events=(events, "Events waiting for your choice", {}), answer_event=(answer_event, "Choose an option, counted from 0", dict(event="integer", choice="integer")), recruit=(recruit, "Raise soldiers in a province", dict(province="integer", amount="integer")), move=(move, "Order an army to a neighbouring province", dict(frm="integer", to="integer", amount="integer")), declare_war=(declare_war, "Declare war", dict(target="string")), improve_relations=(improve_relations, "Improve relations", dict(target="string")), next_turn=(next_turn, "End the turn, once or several times", dict(turns="integer?")), screenshot=(screenshot, "Save a picture of the game", {}), click=(click, "Click at window coordinates", dict(x="integer", y="integer")), raw=(raw, "Read any game value, for debugging", dict(line="string")))
def serve():
    for l in sys.stdin:
        q = json.loads(l); m, i = q.get("method"), q.get("id")
        if i is None: continue
        r = None; err = None
        if m == "initialize": r = dict(protocolVersion=q["params"].get("protocolVersion", "2025-06-18"), capabilities=dict(tools={}), serverInfo=dict(name="holloway", version="1.0"))
        elif m == "tools/list": r = dict(tools=[dict(name=k, description=d, inputSchema=dict(type="object", properties={a: dict(type=t.rstrip("?")) for a, t in p.items()}, required=[a for a, t in p.items() if not t.endswith("?")])) for k, (_, d, p) in T.items()])
        elif m == "tools/call":
            try: r = dict(content=[dict(type="text", text=json.dumps(T[q["params"]["name"]][0](**q["params"].get("arguments", {})), ensure_ascii=False))])
            except Exception as e: r = dict(content=[dict(type="text", text=f"{type(e).__name__}: {e}")], isError=True)
        elif m == "ping": r = {}
        else: err = dict(code=-32601, message="unknown method")
        print(json.dumps(dict(jsonrpc="2.0", id=i, **(dict(error=err) if err else dict(result=r))), ensure_ascii=False), flush=True)
if __name__ == "__main__": serve()
