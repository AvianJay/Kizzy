cmake_minimum_required(VERSION 3.22.1)
project(kizzy_discord LANGUAGES CXX)

find_package(discord_partner_sdk REQUIRED CONFIG)
add_library(kizzy_discord SHARED discord_bridge.cpp)
target_compile_features(kizzy_discord PRIVATE cxx_std_20)
target_link_libraries(kizzy_discord PRIVATE discord_partner_sdk::discord_partner_sdk)
