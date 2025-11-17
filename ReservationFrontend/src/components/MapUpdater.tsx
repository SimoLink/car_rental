import { useEffect } from 'react';
import { useMap } from 'react-leaflet';
import { LatLngExpression } from 'leaflet';

interface MapUpdaterProps {
    mapCenter: LatLngExpression;
    mapZoom: number;
}

const MapUpdater: React.FC<MapUpdaterProps> = ({ mapCenter, mapZoom }) => {
    const map = useMap();

    useEffect(() => {
        if (mapCenter) {
            map.setView(mapCenter, mapZoom);
        }
    }, [mapCenter, mapZoom, map]);

    return null;
};

export default MapUpdater;