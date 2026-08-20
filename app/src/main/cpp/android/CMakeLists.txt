cmake_minimum_required(VERSION 3.8)

option(APP_NAME "Project Name" "eagle")
project(${APP_NAME} CXX)
set(CC_LIB_NAME cocos)
set(CC_PROJECT_DIR ${CMAKE_CURRENT_LIST_DIR})
set(CC_PROJ_SOURCES)
set(CC_COMMON_SOURCES)
set(CC_ALL_SOURCES)

include(${CMAKE_CURRENT_LIST_DIR}/../common/CMakeLists.txt)

cc_android_before_target(${CC_LIB_NAME})
add_library(${CC_LIB_NAME} SHARED ${CC_ALL_SOURCES})
cc_android_after_target(${CC_LIB_NAME})

# 针对 cocos_engine 这个 target, 自定义加密的宏值
target_compile_definitions(cocos_engine PRIVATE GG_TAG="eagle")
target_compile_definitions(cocos_engine PRIVATE GG_KEY="eagle.260820")
