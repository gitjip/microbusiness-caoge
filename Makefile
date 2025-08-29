#
# 'make'        build executable file 'main'
# 'make clean'  removes all .o and executable files
#

# define the Cpp compiler to use
CXX = g++

# define any compile-time flags
CXXFLAGS	:= -std=c++17 -Wall -Wextra -g

# define library paths in addition to /usr/lib
#   if I wanted to include libraries not in /usr/lib I'd specify
#   their path using -Lpath, something like:
LFLAGS =

# define output directory
OUTPUT	:= output

# define source directory
SRC		:= src

# define include directory
INCLUDE	:= include

# define lib directory
LIB		:= lib

ifeq ($(OS),Windows_NT)
MAIN	:= main.exe
SOURCEDIRS	:= $(SRC)
INCLUDEDIRS	:= $(INCLUDE)
LIBDIRS		:= $(LIB)
FIXPATH = $(subst /,\,$1)
RM			:= del /q /f
MD	:= mkdir
else
MAIN	:= main
SOURCEDIRS	:= $(shell find $(SRC) -type d)
INCLUDEDIRS	:= $(shell find $(INCLUDE) -type d)
LIBDIRS		:= $(shell find $(LIB) -type d)
FIXPATH = $1
RM = rm -f
MD	:= mkdir -p
endif

# define any directories containing header files other than /usr/include
INCLUDES	:= $(patsubst %,-I%, $(INCLUDEDIRS:%/=%))

# define the C libs
LIBS		:= $(patsubst %,-L%, $(LIBDIRS:%/=%))

# define the C source files
SOURCES		:= $(wildcard $(patsubst %,%/*.cpp, $(SOURCEDIRS)))

# define the C object files
OBJECTS		:= $(SOURCES:.cpp=.o)

# define the dependency output files
DEPS		:= $(OBJECTS:.o=.d)

#
# The following part of the makefile is generic; it can be used to
# build any executable just by changing the definitions above and by
# deleting dependencies appended to the file from 'make depend'
#

OUTPUTMAIN	:= $(call FIXPATH,$(OUTPUT)/$(MAIN))

all: $(OUTPUT) $(MAIN)
	@echo Executing 'all' complete!

$(OUTPUT):
	$(MD) $(OUTPUT)

$(MAIN): $(OBJECTS)
	$(CXX) $(CXXFLAGS) $(INCLUDES) -o $(OUTPUTMAIN) $(OBJECTS) $(LFLAGS) $(LIBS)

# include all .d files
-include $(DEPS)

# this is a suffix replacement rule for building .o's and .d's from .c's
# it uses automatic variables $<: the name of the prerequisite of
# the rule(a .c file) and $@: the name of the target of the rule (a .o file)
# -MMD generates dependency output files same name as the .o file
# (see the gnu make manual section about automatic variables)
.cpp.o:
	$(CXX) $(CXXFLAGS) $(INCLUDES) -c -MMD $<  -o $@

# MySQL Connector/C++ 配置
MYSQL_ROOT := C:/Program Files/MySQL/mysql-connector-c++-9.4.0-winx64
MYSQL_INCLUDE := $(MYSQL_ROOT)/include
MYSQL_LIB := $(MYSQL_ROOT)/lib64

# 修改现有的编译标志
CXXFLAGS := -std=c++17 -Wall -Wextra -g

# 在现有的 INCLUDES 变量中添加 MySQL 路径
INCLUDES := $(patsubst %,-I%, $(INCLUDEDIRS:%/=%)) -I$(MYSQL_INCLUDE)

# 添加 MySQL 库
ifeq ($(OS),Windows_NT)
MYSQL_LIBS := -lmysqlcppconn8 -lssl -lcrypto
LFLAGS += -L$(MYSQL_LIB)
else
MYSQL_LIBS := -lmysqlcppconn8
LFLAGS += -L/usr/lib/x86_64-linux-gnu
endif

# 更新 LIBS 包含 MySQL 库
LIBS := $(patsubst %,-L%, $(LIBDIRS:%/=%)) $(MYSQL_LIBS)

# 添加 MySQL 检查目标
check-mysql:
    @echo "检查 MySQL Connector/C++ 安装..."
    @if [ -f "$(MYSQL_INCLUDE)/mysqlx/xdevapi.h" ]; then \
        echo "✓ MySQL 头文件找到"; \
    else \
        echo "✗ MySQL 头文件未找到: $(MYSQL_INCLUDE)"; \
        echo "请检查 MySQL Connector/C++ 安装路径"; \
    fi

INCLUDE_PATH = C:/Program Files/MySQL/mysql-connector-c++-9.4.0-winx64/include
LIB_PATH = C:/Program Files/MySQL/mysql-connector-c++-9.4.0-winx64/lib

CXXFLAGS += -I$(INCLUDE_PATH)
LDFLAGS += -L$(LIB_PATH) -lmysqlcppconn

.PHONY: clean
clean:
	$(RM) $(OUTPUTMAIN)
	$(RM) $(call FIXPATH,$(OBJECTS))
	$(RM) $(call FIXPATH,$(DEPS))
	@echo Cleanup complete!

run: all
	./$(OUTPUTMAIN)
	@echo Executing 'run: all' complete!
