cmake_minimum_required(VERSION 3.22)
project(tongchuan_llama CXX C)

# Official ggml-org/llama.cpp source (Allen consented 2026-12-28).
# Override with -DLLAMA_DIR=/path/to/llama.cpp if the source lives elsewhere.
if(NOT DEFINED LLAMA_DIR)
    get_filename_component(LLAMA_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../../llama.cpp" ABSOLUTE)
endif()
message(STATUS "Using llama.cpp at ${LLAMA_DIR}")

set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(LLAMA_OPENSSL OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_LTO OFF CACHE BOOL "" FORCE)

add_subdirectory(${LLAMA_DIR} llama_build)

add_library(tongchuan_llama SHARED bridge.cpp)
target_compile_features(tongchuan_llama PRIVATE cxx_std_17)
target_link_libraries(tongchuan_llama PRIVATE llama ggml android log)
