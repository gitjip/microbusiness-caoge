cmake_minimum_required(VERSION 3.10)
project(MicroBusinessClient)

set(CMAKE_CXX_STANDARD 11)

# 直接设置 vcpkg 工具链文件路径
set(CMAKE_TOOLCHAIN_FILE "D:/business_system0/vcpkg/scripts/buildsystems/vcpkg.cmake")

# 查找依赖库
find_package(PkgConfig QUIET)
if(PkgConfig_FOUND)
    pkg_check_modules(JSONCPP jsoncpp)
endif()

if(NOT JSONCPP_FOUND)
    find_package(jsoncpp CONFIG QUIET)
    if(jsoncpp_FOUND)
        set(JSONCPP_LIBRARIES jsoncpp_lib)
    endif()
endif()

# 包含目录
include_directories(include)

# 添加可执行文件
add_executable(MicroBusinessClient 
    src/MicroBusinessClient.cpp 
    src/main.cpp
)

# 链接库
if(WIN32)
    target_link_libraries(MicroBusinessClient 
        ${JSONCPP_LIBRARIES}
        ws2_32
    )
else()
    target_link_libraries(MicroBusinessClient 
        ${JSONCPP_LIBRARIES}
        pthread
    )
endif()