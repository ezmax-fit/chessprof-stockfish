cmake_minimum_required(VERSION 3.4.1)
project(ReactNativeStockfish)

set (CMAKE_VERBOSE_MAKEFILE ON)
set (CMAKE_CXX_STANDARD 17)

# Include stockfish NNUE
set (NNUE_NAME_BIG nn-1111cefa1111.nnue)
set (NNUE_NAME_SMALL nn-37f18f62d772.nnue)
## Download big NNUE
file(DOWNLOAD https://tests.stockfishchess.org/api/nn/${NNUE_NAME_BIG} ../cpp/${NNUE_NAME_BIG} SHOW_PROGRESS)
file(COPY ../cpp/${NNUE_NAME_BIG} DESTINATION ${CMAKE_BINARY_DIR})
## Download small NNUE
file(DOWNLOAD https://tests.stockfishchess.org/api/nn/${NNUE_NAME_SMALL} ../cpp/${NNUE_NAME_SMALL} SHOW_PROGRESS)
file(COPY ../cpp/${NNUE_NAME_SMALL} DESTINATION ${CMAKE_BINARY_DIR})

# Include stockfish sources and fixes
file(GLOB_RECURSE stockfishCppPaths "../cpp/stockfish/src/*.cpp")
file(GLOB_RECURSE stockfishFixesPaths "../cpp/stockfish/fixes/*.cpp")


add_library(react-native-stockfish            SHARED
            ../cpp/react-native-stockfish.cpp
            cpp-adapter.cpp
            ${stockfishCppPaths}
            ${stockfishFixesPaths}
)

# Specifies a path to native header files.
include_directories(
            ../cpp
            ../cpp/stockfish/fixes
            ../cpp/stockfish/src
            ../cpp/stockfish/src/incbin
            ../cpp/stockfish/src/nnue
            ../cpp/stockfish/src/nnue/features
            ../cpp/stockfish/src/nnue/layers
            ../cpp/stockfish/src/syzygy
)
# ChessProf (30/11/2026): só a rede PEQUENA vai no app (a grande é baixada no Wi-Fi) e o motor usa as instruções do
# processador (NEON) nos aparelhos de 64 bits — sem isso a rede roda no modo genérico, ~7x mais lento.
# USE_PTHREADS: threads de busca com 8 MB de pilha (como no iOS) — com a pilha padrão do Android o motor estourava
# a pilha em posições táticas (SIGSEGV no qsearch, A30s, 30/11/2026)
target_compile_definitions(react-native-stockfish PRIVATE NDEBUG=1 CHESSPROF_REDE_GRANDE_BAIXADA=1 USE_PTHREADS=1)
if (ANDROID_ABI STREQUAL "arm64-v8a")
  target_compile_definitions(react-native-stockfish PRIVATE IS_64BIT=1 USE_POPCNT=1 USE_NEON=8)
  target_compile_options(react-native-stockfish PRIVATE -O3)
endif()
