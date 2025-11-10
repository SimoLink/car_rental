const url = 'http://localhost:8084';
import {AnalyticsReporting, StatisticsDTO, UsageDTO, CarModel, MaintenanceRecord, NoteInt, Reservation, VehicleInt, User, CreateMaintenancePayload, Coordinate} from '../utils/interfaces';
function getCookie(name: string): string {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) {
        const cookie = parts.pop()?.split(';').shift();
        return cookie ?? '';
    }
    return '';
}



async function getCarModel(id : number): Promise<CarModel | undefined> {
    const response = await fetch(`${url}/api/v1/models/${id}`);

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function getAllCarModels(page: number, size: number,model: string,brand: string,segment: string ,engineType: string ,transmissionType: string ,minCostPerDay: number | null,maxCostPerDay: number | null, sort: string): Promise<CarModel[] | undefined> {
    const params = new URLSearchParams({ page: page.toString(), size: size.toString() });

    if (model !== '') params.append("model", model);
    if (brand !== '') params.append("brand", brand);
    if (segment !== '') params.append("segment", segment);
    if (engineType !== '') params.append("engineType", engineType);
    if (transmissionType !== '') params.append("transmissionType", transmissionType);
    if (minCostPerDay !== null) params.append("minCostPerDay", minCostPerDay.toString());
    if (maxCostPerDay !== null) params.append("maxCostPerDay", maxCostPerDay.toString());
    if (sort!== '') params.append("sort", sort);

    const response = await fetch(`${url}/api/v1/models?${params.toString()}`);
    return await response.json();
}

async function addCarModel(carModel: CarModel) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/models`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(carModel)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function updateCarModel(id: number, carModel: CarModel) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/models/${id}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(carModel)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function deleteCarModel(id: number) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    await fetch(`${url}/api/v1/models/${id}`, {
        method: 'DELETE',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    return ;
}

async function getVehicle(id: number): Promise<VehicleInt | undefined> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles/${id}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllVehicles(
    page: number,
    size: number,
    carModelId: number | null,
    status: string,
    pendingCleaningOrRepairs: string,
    key:string,
    order:string
): Promise<VehicleInt[] | undefined> {
    const params = new URLSearchParams({ page: page.toString(), size: size.toString() });
    console.log(pendingCleaningOrRepairs?.toString());
    if (carModelId !== null) params.append("carModelId", carModelId.toString());
    if (status !== '') params.append("status", status);
    if (pendingCleaningOrRepairs !== '') params.append("pendingCleaningOrRepairs", pendingCleaningOrRepairs);
    if (key !== '') params.append("sortBy", key);
    if (order !== '') params.append("sortDirection", order);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function addVehicle(vehicle: {carModelId: number | undefined,
    vin: string,
    vehicleLicencePlate: string,
    kilometresTravelled: number}) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(vehicle)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function updateVehicle(id: number, vehicle: {status: string,
    kilometresTravelled: number,
    pendingCleaningOrRepairs: boolean}) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles/${id}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(vehicle)    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function deleteVehicle(id: number) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    await fetch(`${url}/api/v1/vehicles/${id}`, {
        method: 'DELETE',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    return;
}

async function getMaintenance(id_maintenance: number): Promise<MaintenanceRecord | undefined> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/maintenance/${id_maintenance}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch maintenance record',
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllMaintenance(
    id_vehicle: number | null,
    from: string,
    to: string,
    page: number,
    size: number,
    sortBy: string,
    sortDirection: string
): Promise<MaintenanceRecord[] | undefined> {

    const params = new URLSearchParams({
        page: page.toString(),
        size: size.toString()
    });

    if (id_vehicle !== null) params.append("vehicleId", id_vehicle.toString());
    if (from) params.append("from", from);
    if (to) params.append("to", to);
    if (sortBy) params.append("sortBy", sortBy);
    if (sortDirection) params.append("sortDirection", sortDirection);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/maintenance?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch maintenance records',
            status: response.status,
        };
    }
    return await response.json();
}

async function addMaintenance(maintenance: CreateMaintenancePayload): Promise<MaintenanceRecord> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/maintenance`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(maintenance)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to add maintenance record',
            status: response.status,
        };
    }
    return await response.json();
}

async function updateMaintenance(id_maintenance: number, maintenanceData: CreateMaintenancePayload): Promise<MaintenanceRecord> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/maintenance/${id_maintenance}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(maintenanceData)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to update maintenance record',
            status: response.status,
        };
    }
    return await response.json();
}

async function changeVehicleStatus(vehicleId: number, status: string): Promise<void> {
    const xsrfToken = getCookie('XSRF-TOKEN');
    const params = new URLSearchParams({ status });

    const response = await fetch(`${url}/api/v1/maintenance/updateStatus/${vehicleId}?${params.toString()}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to change vehicle status',
            status: response.status,
        };
    }
}
async function getNotes(id: number, page:number, size: number, from:string,to: string,author:string ,key:string,order:string): Promise<NoteInt[] | undefined> {
    const params = new URLSearchParams({ page: page.toString(), size: size.toString() });

    if (author !== '') params.append("author", author);
    if (from !== '') params.append("from", from);
    if (to !== '') params.append("to", to);
    if (key !== '') params.append("sortBy", key);
    if (order !== '') params.append("sortDirection", order);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles/${id}/notes?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function addNote(id: number, note: NoteInt) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles/${id}/notes`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(note)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllReservations(
    page: number,
    size: number,
    sortBy: string,
    sortDirection: string,
    userId?: string | null,
    vehicleId?: number | null,
    startDate?: string | null,
    endDate?: string | null
): Promise<Reservation[] | undefined> {
    const params = new URLSearchParams({
        page: page.toString(),
        size: size.toString(),
        sortBy: sortBy,
        sortDirection: sortDirection
    });

    if (userId) params.append("userId", userId);
    if (vehicleId !== null && vehicleId !== undefined) params.append("vehicleId", vehicleId.toString());
    if (startDate) params.append("startDate", startDate);
    if (endDate) params.append("endDate", endDate);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/reservations?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function getReservationById(reservationId: number): Promise<Reservation | undefined> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/reservations/${reservationId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        if (response.status === 404) {
            return undefined;
        }
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function pickupReservation(reservationId: number): Promise<void> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/reservations/${reservationId}/pickup`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status
        };
    }
}

async function updateReservation(id: number, reservation: Reservation): Promise<Reservation> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/reservations/${id}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(reservation)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status
        };
    }

    return await response.json();
}

async function deleteReservation(id: number, reason?: string): Promise<void> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const endpoint = new URL(`${url}/api/v1/reservations/${id}`);
    if (reason) {
        endpoint.searchParams.append('reason', reason);
    }

    const response = await fetch(endpoint.toString(), {
        method: 'DELETE',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
}

async function addReservation(reservation: Reservation): Promise<Reservation> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/reservations`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(reservation)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status
        };
    }

    return await response.json();
}

async function returnReservation(reservationId: number, damages: number[], returnDate: string, kmDriven: number): Promise<void> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const payload = {
        damage: damages,
        returnDate: returnDate,
        kmDriven: kmDriven
    };

    const response = await fetch(`${url}/api/v1/reservations/${reservationId}/return`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status
        };
    }
}

async function addUser(user: User): Promise<User> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/users`, {
        method: 'POST',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(user)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function getUser(id: string): Promise<User> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/users/${id}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function getAllUsers(): Promise<User[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/users`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllCustomers(): Promise<User[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/customers`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllStaff(): Promise<User[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/staff`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function getAllFleetManagers(): Promise<User[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/fleet-managers`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

async function updateUser(id: string, user: Partial<User>): Promise<User> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/users/${id}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(user)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }

    return await response.json();
}

async function deleteUser(id: string): Promise<void> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`http://localhost:8084/api/v1/users/${id}`, {
        method: 'DELETE',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
}

async function createPayment(reservationId: string, payInfo: { startDate: string; endDate: string; price: number }) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const res = await fetch(`http://localhost:8084/api/v1/orders/create/${reservationId}`, {
        method: 'PUT',
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': xsrfToken,
        },
        body: JSON.stringify(payInfo)
    });

    if (!res.ok) throw new Error(await res.text());
    return await res.text();
}

async function getPayment(token: string) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const res = await fetch(`http://localhost:8084/api/v1/orders/${token}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!res.ok) throw new Error(await res.text());
    return await res.json();
}

async function getPaymentByReservation(reservationId: number) {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const res = await fetch(`http://localhost:8084/api/v1/orders/by-reservation/${reservationId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });
    if (!res.ok) throw new Error("Payment not found");
    return await res.json();
}


async function getAvailableVehicles(
    startDate: string,
    endDate: string,
    page: number,
    size: number,
    key: string,
    order: string
): Promise<VehicleInt[] | undefined> {

    const params = new URLSearchParams({
        startDate: startDate,
        endDate: endDate,
        page: page.toString(),
        size: size.toString()
    });

    if (key !== '') params.append("sortBy", key);
    if (order !== '') params.append("sortDirection", order);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/vehicles/available?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail,
            status: response.status,
        };
    }
    return await response.json();
}

export async function getAllCoordinatesByVehicle(vehicleId: number): Promise<Record<number, Coordinate[]>> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/coordinates/vehicle/${vehicleId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch coordinates for vehicle',
            status: response.status,
        };
    }
    return await response.json();
}

export async function getAllCoordinatesByReservation(reservationId: number): Promise<Coordinate[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/coordinates/reservation/${reservationId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch coordinates for reservation',
            status: response.status,
        };
    }
    return await response.json();
}

export async function getLatestCoordinatesForAllVehicles(): Promise<Coordinate[]> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/coordinates/latest`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch latest coordinates for all vehicles',
            status: response.status,
        };
    }
    return await response.json();
}

export async function getLatestCoordinateForVehicle(vehicleId: number): Promise<Coordinate | null> {
    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/coordinates/latest/${vehicleId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch latest coordinate for vehicle',
            status: response.status,
        };
    }

    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

async function getAnalyticsReservations(
    airConditioning: boolean | null,
    usb: boolean | null,
    radio: boolean | null,
    bluetooth: boolean | null,
    startDate: string | null,
    endDate: string | null
): Promise<AnalyticsReporting[]> {

    const params = new URLSearchParams();
    if (airConditioning !== null) params.append("airConditioning", airConditioning.toString());
    if (usb !== null) params.append("usb", usb.toString());
    if (radio !== null) params.append("radio", radio.toString());
    if (bluetooth !== null) params.append("bluetooth", bluetooth.toString());
    if (startDate) params.append("startDate", startDate);
    if (endDate) params.append("endDate", endDate);

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/analytics/reservations?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch analytics reservations',
            status: response.status,
        };
    }
    return await response.json();
}

async function getStatistics(
    startDate: string,
    endDate: string
): Promise<Record<string, StatisticsDTO[]>> {

    const params = new URLSearchParams({
        startDate: startDate,
        endDate: endDate
    });

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/analytics/statistics?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch statistics',
            status: response.status,
        };
    }
    return await response.json();
}

async function getVehicleUsage(
    startDate: string,
    endDate: string
): Promise<Record<string, UsageDTO>> {

    const params = new URLSearchParams({
        startDate: startDate,
        endDate: endDate
    });

    const xsrfToken = getCookie('XSRF-TOKEN');

    const response = await fetch(`${url}/api/v1/analytics/vehicle-usage?${params.toString()}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'X-XSRF-TOKEN': xsrfToken,
        },
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw {
            message: errorData.detail || 'Failed to fetch vehicle usage',
            status: response.status,
        };
    }
    return await response.json();
}

const API = {
    getCarModel,
    getAllCarModels,
    addCarModel,
    updateCarModel,
    deleteCarModel,
    getVehicle,
    getAllVehicles,
    addVehicle,
    updateVehicle,
    deleteVehicle,
    getMaintenance,
    getAllMaintenance,
    addMaintenance,
    updateMaintenance,
    getNotes,
    addNote,
    getAllReservations,
    updateReservation,
    deleteReservation,
    addReservation,
    addUser,
    getUser,
    getAllUsers,
    getAllCustomers,
    getAllStaff,
    getAllFleetManagers,
    updateUser,
    deleteUser,
    returnReservation,
    createPayment,
    getPayment,
    getPaymentByReservation,
    getAvailableVehicles,
    changeVehicleStatus,
    getAllCoordinatesByVehicle,
    getAllCoordinatesByReservation,
    getLatestCoordinatesForAllVehicles,
    getLatestCoordinateForVehicle,
    getReservationById,
    pickupReservation,
    getAnalyticsReservations,
    getStatistics,
    getVehicleUsage
}

export default API;
