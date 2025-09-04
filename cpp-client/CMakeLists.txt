cmake_minimum_required(VERSION 3.10)
project(MicroBusinessClient)

set(CMAKE_CXX_STANDARD 11)

# 设置 vcpkg 工具链文件
set(CMAKE_TOOLCHAIN_FILE "D:/business_system0/vcpkg/scripts/buildsystems/vcpkg.cmake")

# 手动添加 vcpkg 安装路径到 CMAKE_PREFIX_PATH
list(APPEND CMAKE_PREFIX_PATH "D:/business_system0/vcpkg/installed/x64-windows")

# 查找 JsonCpp 库
find_package(jsoncpp CONFIG REQUIRED)
find_package(spdlog REQUIRED)

# 包含目录
include_directories(include)

# 添加可执行文件
add_executable(main
    src/MicroBusinessClient.cpp 
    src/main.cpp
)

# 链接库
if(WIN32)
    target_link_libraries(main
        JsonCpp::JsonCpp
        ws2_32
        spdlog::spdlog
    )
else()
    target_link_libraries(main
        JsonCpp::JsonCpp
        pthread
        spdlog::spdlog
    )
endif()