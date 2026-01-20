cmake_minimum_required(VERSION 4.1.2)
project("aiquiz-secrets")

add_library(aiquiz-secrets SHARED secrets.cpp)

target_link_libraries(aiquiz-secrets
    android
    log
)
