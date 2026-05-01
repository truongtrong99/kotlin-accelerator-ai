cmake_minimum_required(VERSION 4.1.2)
project("kta-secrets")

add_library(kta-secrets SHARED secrets.cpp)

target_link_libraries(kta-secrets
    android
    log
)
