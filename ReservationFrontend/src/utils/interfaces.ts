
export type VehicleStatus = "AVAILABLE" | "UNDER_MAINTENANCE" | "RENTED";

export const vehicleStatusOptions = [
    { value: "AVAILABLE", label: "Available" },
    { value: "UNDER_MAINTENANCE", label: "Under Maintenance" },
    { value: "RENTED", label: "Rented" }
];

export const engineTypeOptions: { value: string; label: string; }[] = [
    { value: "PETROL", label: "Petrol" },
    { value: "DIESEL", label: "Diesel" },
    { value: "ELECTRIC", label: "Electric" },
    { value: "HYBRID", label: "Hybrid" },
];

export const transmissionTypeOptions: { value: string; label: string; }[] = [
    { value: "MANUAL", label: "Manual" },
    { value: "AUTOMATIC", label: "Automatic" },
];

export const drivetrainOptions: { value: string; label: string; }[] = [
    { value: "FWD", label: "FWD" },
    { value: "RWD", label: "RWD" },
    { value: "AWD", label: "AWD" },
];

export const infotainmentOptionsList = [
    { value: "radio", label: "Radio" },
    { value: "usb", label: "USB" },
    { value: "bluetooth", label: "Bluetooth" },
];

export type ReservationStatus = "PENDING_PAYMENT" | "CONFIRMED" | "IN_USE" | "COMPLETED" | "PAYMENT_IN_PROGRESS";

export interface MaintenanceRecord {
    maintenanceId: number;
    vehicleId: number;
    defectDescription?: string;
    maintenanceDescription?: string;
    serviceDate: string;
    endServiceDate?: string;
}

export interface CreateMaintenancePayload {
    vehicleId: number;
    defectDescription?: string;
    maintenanceDescription?: string;
    serviceDate: string;
    endServiceDate?: string;
}

export interface CarModel {
    carModelId: number;
    brand: string;
    model: string;
    modelYear: number;
    segment: string;
    numberOfDoors: number;
    seatingCapacity: number;
    luggageCapacity: number;
    category: string;
    engineType: string;
    transmissionType: string;
    drivetrain: string;
    motorDisplacement?: number;
    airConditioning: boolean;
    infotainmentOptions: string[];
    safetyFeatures: string[];
    costPerDay: number;
}

export interface VehicleInt {
    vehicleId: number;
    licensePlate: string;
    vin: string;
    status: VehicleStatus;
    kilometresTravelled: number;
    pendingCleaningOrRepairs: boolean;
    carModel: string;
}

export interface NoteInt{
    id: number;
    content: string;
    author: string;
    createdAt: string;
}

export interface Reservation {
    reservationId: number;
    startDate: string;
    endDate: string;
    vehicleId: number;
    userId: string;
    status: ReservationStatus;
    returnDate?: string | null;
}

export interface VehicleWithDetails extends VehicleInt {
    carModelDetails: CarModel;
}

export type Role = "CUSTOMER" | "STAFF" | "FLEET_MANAGER" | "MANAGER";

export interface User {
    id?: string;
    name: string;
    email: string;
    phoneNumber: string;
    address: string;
    dateOfBirth: string;
    role: Role;
    reliabilityScore?: number;
    preferences?: string;
}

export interface Coordinate {
    trackingId?: number;
    vehicleId?: number;
    reservationId?: number;
    latitude?: number;
    longitude?: number;
    timestamp?: string;
}

export interface AnalyticsReporting {
    id: number;
    reservationId: number;
    status: string;
    userId: string;
    brand: string;
    carModel: string;
    modelYear: number;
    segment: string;
    airConditioning: boolean;
    usb: boolean;
    radio: boolean;
    bluetooth: boolean;
    category: string;
    engineType: string;
    transmissionType: string;
    costPerDay: number;
    vin: string;
    startDate: string;
    endDate: string;
    returnDate: string | null;
    price: number;
    changedCar: boolean;
    kmDriven: number | null;
}

export interface StatisticsDTO {
    description: string;
    firstValue: number;
    secondValue: number;
}

export interface UsageDTO {
    brand: string;
    carModel: string;
    modelYear: number;
    segment: string;
    category: string;
    engineType: string;
    transmissionType: string;
    hours: string;
    kmDriven: number;
    totalReservation: number;
}