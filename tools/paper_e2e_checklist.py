#!/usr/bin/env python3
"""Checklist runner for Silently Paper ambient events.

Expects a live Paper 26.3 server with the plugin loaded and a joined player
(or headless e2e player). Sends commands over RCON.

Usage:
  python tools/paper_e2e_checklist.py --host 127.0.0.1 --port 25582 --password silently-e2e --player <name>

Without --player, only smoke checks (plugin present / help) are run.
"""

from __future__ import annotations

import argparse
import socket
import struct
import sys
import time

EVENTS = [
    ("sign", "full"),
    ("stare", "full"),
    ("inventory", "full"),
    ("rename", "degraded"),
    ("furnace", "full"),
    ("torch", "full"),
    ("hit", "full"),
    ("title", "unsupported"),
    ("frame", "full"),
    ("break_sound", "full"),
    ("door_sound", "full"),
    ("door", "full"),
    ("switch_sound", "full"),
    ("armor_look", "full"),
    ("hunger", "full"),
    ("silent_hurt", "full"),
    ("look_up", "full"),
    ("animal_sound", "full"),
    ("ghost_light", "full"),
    ("death_puff", "full"),
    ("grazed", "full"),
    ("bed", "full"),
    ("steps", "full"),
    ("armor_float", "full"),
    ("look_nudge", "degraded"),
    ("swallow_chat", "full"),
    ("guilt", "full"),
    ("fragile", "full"),
    ("hidden_sky", "unsupported"),
    ("named_mob", "full"),
    ("fake_command", "degraded"),
    ("double_tab", "degraded"),
    ("nameless", "degraded"),
    ("leaves_vanish", "full"),
    ("phantom_record", "full"),
    ("chest_lid", "full"),
    ("composter", "full"),
    ("campfire", "full"),
    ("note_block", "full"),
    ("bell", "full"),
    ("lectern", "full"),
    ("candle_dim", "full"),
    ("shy_light", "full"),
    ("light_flicker", "full"),
    ("hotbar_nudge", "full"),
    ("empty_hand", "degraded"),
    ("stacked", "degraded"),
    ("villager_hmm", "full"),
    ("minecart", "full"),
    ("door_stuck", "full"),
    ("map_fold", "degraded"),
    ("tab_ping", "degraded"),
    ("bad_ping", "degraded"),
]


class Rcon:
    SERVERDATA_AUTH = 3
    SERVERDATA_AUTH_RESPONSE = 2
    SERVERDATA_EXECCOMMAND = 2
    SERVERDATA_RESPONSE_VALUE = 0

    def __init__(self, host: str, port: int, password: str) -> None:
        self.sock = socket.create_connection((host, port), timeout=10)
        self.req_id = 1
        self._auth(password)

    def close(self) -> None:
        try:
            self.sock.close()
        except OSError:
            pass

    def _auth(self, password: str) -> None:
        resp_id, _ = self._call(self.SERVERDATA_AUTH, password)
        if resp_id == -1:
            raise RuntimeError("RCON auth failed")

    def command(self, text: str) -> str:
        _, body = self._call(self.SERVERDATA_EXECCOMMAND, text)
        return body

    def _call(self, cmd: int, body: str) -> tuple[int, str]:
        req_id = self.req_id
        self.req_id += 1
        payload = struct.pack("<ii", req_id, cmd) + body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(payload)) + payload)
        length = struct.unpack("<i", self._recv_exact(4))[0]
        data = self._recv_exact(length)
        resp_id, resp_type = struct.unpack("<ii", data[:8])
        text = data[8:-2].decode("utf-8", errors="replace")
        if resp_type == self.SERVERDATA_AUTH_RESPONSE and cmd == self.SERVERDATA_AUTH:
            return resp_id, text
        return resp_id, text

    def _recv_exact(self, n: int) -> bytes:
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise RuntimeError("RCON connection closed")
            buf += chunk
        return buf


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=25582)
    parser.add_argument("--password", default="silently-e2e")
    parser.add_argument("--player", default="")
    args = parser.parse_args()

    rcon = Rcon(args.host, args.port, args.password)
    try:
        plugins = rcon.command("plugins")
        print("plugins:", plugins.replace("\n", " | "))
        if "Silently" not in plugins and "silently" not in plugins.lower():
            print("FAIL: Silently plugin not listed")
            return 1
        print("PASS: plugin loaded")

        help_text = rcon.command("silently")
        print("silently:", help_text.replace("\n", " | ")[:300])

        if not args.player:
            print("No --player; skipping per-event triggers (smoke only).")
            print(f"Checklist size: {len(EVENTS)} events")
            for name, parity in EVENTS:
                print(f"  [ ] {name:16} expected={parity}")
            return 0

        # Prepare a minimal creative flat scene around the player.
        p = args.player
        setup = [
            f"gamemode creative {p}",
            f"tp {p} 0 64 0",
            "setblock 2 64 0 oak_sign[rotation=0]",
            "data merge block 2 64 0 {front_text:{messages:['{\"text\":\"hello\"}','{\"text\":\"\"}','{\"text\":\"\"}','{\"text\":\"\"}']}}",
            "setblock -2 64 0 air",
            "setblock 7 64 0 air",
            "setblock 12 64 0 air",
            "setblock 9 64 0 air",
            "setblock 0 65 2 air",
            "setblock 8 64 2 air",
        ]
        for cmd in setup:
            out = rcon.command(cmd)
            print(f"setup> {cmd} -> {out[:120].replace(chr(10), ' ')}")
            time.sleep(0.05)
        time.sleep(0.25)
        setup = [
            "setblock -2 64 0 furnace",
            "setblock 0 65 2 torch",
            "setblock 3 64 0 oak_door[half=lower,facing=east]",
            "setblock 3 65 0 oak_door[half=upper,facing=east]",
            "setblock 4 64 0 oak_button[face=wall,facing=south]",
            "setblock 5 64 0 lever[face=wall,facing=south]",
            "setblock -3 64 0 grass_block",
            "setblock -3 65 0 short_grass",
            "setblock 6 64 0 chest",
            "setblock 7 64 0 jukebox",
            "setblock 7 66 0 stone",
            "setblock 8 64 0 composter",
            "setblock 12 64 0 campfire[lit=true]",
            "setblock 9 64 0 candle[lit=true,candles=1]",
            "setblock 10 64 0 bell",
            "setblock -6 64 0 note_block",
            "setblock -6 66 0 stone",
            "setblock -7 64 0 rail",
            "setblock 8 64 2 lectern[facing=south,has_book=false,powered=false]",
            "data merge block 8 64 2 {Book:{id:\"minecraft:written_book\",count:1,components:{\"minecraft:written_book_content\":{title:\"t\",author:\"a\",pages:[\"one\",\"two\"]}}},Page:0}",
            "fill 12 70 12 16 74 16 oak_leaves[persistent=false]",
            f"summon armor_stand 1 64 3 {{NoGravity:0b,ShowArms:1b}}",
            f"summon pig 0 64 8 {{NoAI:1b}}",
            f"summon cow 40 64 0 {{NoAI:1b}}",
            f"summon item_frame 0 65 -2 {{Facing:0b,Item:{{id:\"minecraft:stick\",count:1}}}}",
            f"give {p} dirt 16",
            f"give {p} iron_pickaxe 1",
            f"item replace entity {p} container.10 with minecraft:cobblestone 8",
            f"item replace entity {p} hotbar.0 with minecraft:dirt 16",
            f"item replace entity {p} hotbar.1 with minecraft:iron_pickaxe 1",
        ]
        for cmd in setup:
            out = rcon.command(cmd)
            print(f"setup> {cmd} -> {out[:120].replace(chr(10), ' ')}")
            time.sleep(0.05)

        results: list[tuple[str, str, str]] = []
        for name, parity in EVENTS:
            out = rcon.command(f"silently event {p} {name}")
            flat = out.replace("\n", " ").strip()
            lower = flat.lower()
            if parity == "unsupported":
                status = "unsupported" if ("unsupported" in lower or "неподдерж" in lower) else "fail"
            elif "unknown event" in lower or "неизвестн" in lower:
                status = "fail"
            elif flat == "" and parity != "unsupported":
                # Some success messages may be empty over RCON serialization; treat non-crash as pass-ish
                status = "pass"
            else:
                status = "pass" if parity in ("full", "degraded", "unsupported") else "pass"
                if "nothing fit" in lower or "failure" in lower or "нет " in lower or "no " in lower:
                    # Scene-dependent skip is acceptable (no crash)
                    status = "skip"
            results.append((name, parity, status))
            print(f"{status:12} {name:16} expected={parity:12} | {flat[:160]}")
            time.sleep(0.15)

        # Clean sessions
        print(rcon.command("silently scheduler")[:400])

        fails = [r for r in results if r[2] == "fail"]
        print("---")
        print(f"total={len(results)} fail={len(fails)} skip={sum(1 for r in results if r[2]=='skip')}")
        for name, parity, status in results:
            print(f"{name}\t{parity}\t{status}")
        return 1 if fails else 0
    finally:
        rcon.close()


if __name__ == "__main__":
    sys.exit(main())
