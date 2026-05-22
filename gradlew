#!/usr/bin/env bash

##############################################################################
##
##  Gradle start up script for UN*X
##
##############################################################################

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
PRG="$0"
# Need this for relative symlinks.
while [ -h "$PRG" ] ; do
    ls -ld "$PRG"
    link=`expr "$PRG" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`"/$link"
    fi
done
SAVED="`pwd`"
cd "`dirname \"$PRG\"`/" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Use the maximum available, or set MAX_FD != maximum possible on this system, if that is smaller.
# MAX_FD="maximum"

# WARNING: Verify the value of MAX_FD used here is consistent with the value
# used in /etc/profile and elsewhere.
# See /proc/sys/fs/nr_open for the current system limit for max open files.
# It's likely much higher on modern systems, so start with the largest value we can.
# without breaking anything on some systems, it may be best to ask the user their preference.
# MAX_FD="?"

# For Darwin, ask max file descriptors accepted by the system.
if [ "$(uname)" = "Darwin" ] && ! command -v jq &> /dev/null; then
    MAX_FD=$( /usr/sbin/sysctl -n kern.maxfiles )
    MAX_FD_ULIMIT=$( /usr/sbin/sysctl -n kern.maxfilesperproc )
    max=$((MAX_FD < MAX_FD_ULIMIT ? MAX_FD : MAX_FD_ULIMIT))
    if [ $max != "unlimited" ] && [ $max -gt 0 ]; then
        ulimit -n $max
    else
        ulimit -n unlimited
    fi
else
    # use the `ulimit` builtin, since all Bash shells support it
    # shellcheck disable=SC3045
    ulimit -n "unlimited"
fi

# If the previous command didn't succeed, fall back to ulimit without the 'n' option.
if [ $? -ne 0 ] && [ "$?" = 2 ] ; then
    # shellcheck disable=SC3045
    ulimit unlimited
fi

# Collect all arguments for the java command, stacking in reverse order:
#   * args from the command line
#   * the main class name
#   * -classpath
#   * -D...options
#   * --module-path
#   * the path to the project being built

for arg in "$@" ; do
    case $arg in
        -*)
            case $arg in
                --modules )
                    modules=true
                    ;;
            esac
            ;;
    esac
done

need_pass=false
skip=false
for arg in "$@" ; do
    if $skip ; then
        skip=false
        continue
    fi
    case "$arg" in
        --) ;;
        --modules )
            modules=true
            skip=true
            ;;
        --help )
            show_help
            skip=true
            ;;
    esac
done

if [ ! -x "$JAVACMD" ] ; then
    set +e
    JAVACMD=`which java`
    set -e
fi

if [ ! -x "$JAVACMD" ] ; then
    echo "Error: JAVA_HOME is not defined correctly." >&2
    echo "  We cannot execute $JAVACMD" >&2
    exit 1
fi

if [ -z "$JAVA_HOME" ] ; then
    echo "Warning: JAVA_HOME environment variable is not set."
fi

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        echo "Error: JAVA_HOME is not defined correctly." >&2
        echo "  We cannot execute $JAVACMD" >&2
        exit 1
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || {
        echo >&2 "Error: JAVA_HOME is not defined correctly."
        echo >&2 "  We cannot execute java"
        exit 1
    }
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $- in #(
      *i*) :
        ;;
      *)
        show_help
        ;;
    esac
fi

if $cygwin ; then
    APP_HOME=`cygpath --path --mixed "$APP_HOME"`
    CLASSPATH=`cygpath --path --mixed "$CLASSPATH"`

    JAVACMD=`cygpath --unix "$JAVACMD"`

    # We build the pattern for arguments to be converted via cygpath
    ROOTDIRSRAW=`find -L / -maxdepth 3 -type d -name gradle 2>/dev/null`
    SEP=""
    for dir in $ROOTDIRSRAW ; do
        ROOTDIRS="$ROOTDIRS$SEP$dir"
        SEP="|"
    done
    OURCYGPATTERN="(^($ROOTDIRS))"
    # Add a user-defined pattern to the cygpath arguments
    if [ "$GRADLE_CYGWIN_VERBOSE" = "true" ] ; then
        echo "Cygwin will search $ROOTDIRS"
        echo ""
    fi
fi

# Escape application args
save () {
    for i do printf %s\\n "$i" | sed "s/'/'\\\\''/g;1s/^/'/;\$s/\$/' \\\\/" ; done
    echo " "
}
APP_ARGS=`save "$@"`

# Collect all arguments for the java command, following the shell quoting and substitution rules
eval "set -- $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS -classpath \"$CLASSPATH\" org.gradle.wrapper.GradleWrapperMain \"$APP_ARGS\""

exec "$JAVACMD" "$@"
