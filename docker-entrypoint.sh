#!/bin/sh

if [ -n "${OVERPASS_URL}" ] ; then
    CATALINA_OPTS="${CATALINA_OPTS} -DoverpassUrl=${OVERPASS_URL}"
fi

if [ -n "${SRTM_DIRECTORY}" ] ; then
    CATALINA_OPTS="${CATALINA_OPTS} -DsrtmDataDirectory=${SRTM_DIRECTORY}"
fi

export CATALINA_OPTS
exec catalina.sh run
