cmake_minimum_required(VERSION 3.22.1)
project("app-secrets")

add_library(app-secrets SHARED secrets.cpp)

target_link_libraries(app-secrets
    android
    log
)
