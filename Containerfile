# Imagem de build do app: JDK 21 + Android SDK com versões fixadas.
# A tag da imagem é derivada do conteúdo deste arquivo (veja scripts/gradle.sh).
FROM docker.io/library/eclipse-temurin:21-jdk-noble

ARG CMDLINE_TOOLS_VERSION=17093898
ARG ANDROID_PLATFORM=platforms;android-37.2
ARG ANDROID_BUILD_TOOLS=build-tools;37.0.0

ENV ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    GRADLE_USER_HOME=/gradle
ENV PATH=$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH

RUN apt-get update \
 && apt-get install -y --no-install-recommends unzip curl ca-certificates git \
 && rm -rf /var/lib/apt/lists/*

RUN mkdir -p "$ANDROID_HOME/cmdline-tools" \
 && curl -fsSLo /tmp/cmdline-tools.zip "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip" \
 && unzip -q /tmp/cmdline-tools.zip -d "$ANDROID_HOME/cmdline-tools" \
 && mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest" \
 && rm /tmp/cmdline-tools.zip \
 && yes | sdkmanager --licenses >/dev/null \
 && sdkmanager --install "platform-tools" "$ANDROID_PLATFORM" "$ANDROID_BUILD_TOOLS" >/dev/null \
 && chmod -R a+rwX "$ANDROID_HOME" \
 && mkdir -p /gradle && chmod 777 /gradle

WORKDIR /workspace
