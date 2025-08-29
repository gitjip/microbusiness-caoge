cmake_minimum_required(VERSION 3.10)
project(MicroBusinessClient)

set(CMAKE_CXX_STANDARD 11)

# 查找依赖库
find_package(JsonCpp REQUIRED)

# 包含目录
include_directories(include)

# 添加可执行文件
add_executable(MicroBusinessClient 
    src/MicroBusinessClient.cpp 
    src/main.cpp
)

# 链接库
target_link_libraries(MicroBusinessClient 
    ${JSONCPP_LIBRARIES}
)

if(UNIX AND NOT APPLE)
    target_link_libraries(MicroBusinessClient pthread)
endif()