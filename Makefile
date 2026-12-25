TARGET := iphone:clang:latest:14.0
ARCHS := arm64 arm64e

include $(THEOS)/makefiles/common.mk

LIBRARY_NAME = BrawlLagger
BrawlLagger_FILES = Lagger.m
BrawlLagger_CFLAGS = -fobjc-arc
BrawlLagger_FRAMEWORKS = UIKit Foundation

include $(THEOS_MAKE_PATH)/library.mk
