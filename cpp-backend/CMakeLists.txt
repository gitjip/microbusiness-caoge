cmake_minimum_required(VERSION 3.16)
project(CppBackendServer)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# 设置输出目录
set(CMAKE_RUNTIME_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/bin)

# 查找vcpkg包
find_package(PkgConfig REQUIRED)
find_package(jsoncpp CONFIG REQUIRED)
find_package(spdlog CONFIG REQUIRED)
find_package(httplib CONFIG REQUIRED)

# 包含目录
include_directories(${CMAKE_SOURCE_DIR}/include)
include_directories(${CMAKE_SOURCE_DIR}/../cpp-client/include)

# 源文件
set(SOURCES
    src/main.cpp
    src/HttpApiServer.cpp
    ../cpp-client/src/MicroBusinessClient.cpp
)

# 创建可执行文件
add_executable(cpp-backend-server ${SOURCES})

# 链接库
target_link_libraries(cpp-backend-server
    JsonCpp::JsonCpp
    spdlog::spdlog
    httplib::httplib
    ws2_32
)

# Windows特定设置
if(WIN32)
    target_compile_definitions(cpp-backend-server PRIVATE WIN32_LEAN_AND_MEAN)
    target_link_libraries(cpp-backend-server ws2_32 wsock32)
endif()

# 设置编译选项
target_compile_options(cpp-backend-server PRIVATE
    $<$<CXX_COMPILER_ID:MSVC>:/W4>
    $<$<NOT:$<CXX_COMPILER_ID:MSVC>>:-Wall -Wextra -Wpedantic>
)