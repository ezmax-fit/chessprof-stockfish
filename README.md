# ChessProf — Stockfish engine source

This repository contains the **complete source code of the chess engine** used by the ChessProf app, as required by
the GNU General Public License version 3. It contains only the engine and the bridge that runs it inside the app —
nothing else from ChessProf.

- **Engine:** [Stockfish](https://stockfishchess.org) 17 — Copyright © 2004-2024 The Stockfish developers (see
  `stockfish/AUTHORS`). Free software under the **GNU GPL version 3** (`stockfish/Copying.txt`). It comes with
  **ABSOLUTELY NO WARRANTY**.
- **Bridge:** [`@loloof64/react-native-stockfish`](https://github.com/loloof64/ReactNativeStockfish) 0.3.3 (MIT,
  `ponte/LICENSE`), which runs Stockfish inside a React Native app and talks to it through the standard UCI protocol.

ChessProf talks to the engine **only through UCI** (text commands such as `position …` / `go …` and the engine's
`info …` / `bestmove …` replies).

## What is here
| Path | What |
|---|---|
| `stockfish/` | Stockfish 17 source **exactly as shipped in the app** (our changes already applied) |
| `stockfish/src/nn-37f18f62d772.nnue` | the small NNUE network embedded in the app |
| `ponte/` | the bridge (iOS / Android / C++ / TypeScript), with our changes applied |
| `chessprof.patch` | our changes as a single patch against the original `@loloof64/react-native-stockfish` 0.3.3 package |

The **big NNUE network** (`nn-1111cefa1111.nnue`, 75 MB) is not embedded in the app: on capable devices it is
downloaded later, unmodified, from our servers. It is the official Stockfish 17 network, also available at
<https://tests.stockfishchess.org/api/nn/nn-1111cefa1111.nnue>.

## Our changes (all in `chessprof.patch`)
1. **Big network optional** (`CHESSPROF_REDE_GRANDE_BAIXADA`): only the small network is embedded; without the big one
   the engine keeps working with the small one (instead of exiting); a downloaded big network is loaded through the
   standard `EvalFile` UCI option. Files: `nnue/network.cpp`, `nnue/network.h`, `evaluate.cpp`, `nnue/nnue_misc.cpp`.
2. **Output without delay:** the bridge delivered one piece of engine output every 100 ms; it now delivers each piece as
   soon as it is ready. Files: `ponte/ios/ReactNativeStockfish.mm`, `ponte/android/src/main/java/.../ReactNativeStockfishModule.kt`.
3. **Android:** search threads with an 8 MB stack (`USE_PTHREADS`), as on iOS — the default stack overflowed in tactical
   positions; CPU instructions enabled (below). File: `ponte/android/CMakeLists.txt`.

## How it is built
- **iOS** (CocoaPods, target `ReactNativeStockfish`): `GCC_OPTIMIZATION_LEVEL=3` and preprocessor definitions
  `NDEBUG=1 IS_64BIT=1 USE_POPCNT=1 USE_NEON=8 CHESSPROF_REDE_GRANDE_BAIXADA=1`.
- **Android** (CMake, see `ponte/android/CMakeLists.txt`): `NDEBUG=1 CHESSPROF_REDE_GRANDE_BAIXADA=1 USE_PTHREADS=1`, and
  for `arm64-v8a` also `IS_64BIT=1 USE_POPCNT=1 USE_NEON=8 -O3`.

## The website
The ChessProf website (chessprof.net) runs **Stockfish 19** in the browser using the official, **unmodified**
[stockfish.js](https://github.com/nmrugg/stockfish.js) 19.0.1 build (GPL v3); its source is at
<https://github.com/nmrugg/stockfish.js/tree/v19.0.1>.

## License
The engine and our changes to it are distributed under the **GNU General Public License version 3**
(<https://www.gnu.org/licenses/gpl-3.0.html>). The bridge is under the MIT license.

Contact: hello@chessprof.net
