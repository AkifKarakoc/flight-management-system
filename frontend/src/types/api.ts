// types/api.ts
export interface LoginRequest {
    username: string
    password: string
}

export interface UserInfo {
    id: number
    username: string
    email: string
    fullName: string
    role: string
    isSuperAdmin?: boolean
    lastLogin: string
}

export interface AuthenticationResponse {
    accessToken: string
    tokenType: string
    expiresIn: number
    user: UserInfo
}

export interface Airport {
    id: number
    iata: string
    icao: string
    name: string
    city: string
    country: string
    type: 'INTERNATIONAL' | 'DOMESTIC' | 'MILITARY' | 'CARGO_HUB'
    active: boolean
    createdAt: string
    updatedAt: string
}

export interface Airline {
    id: number
    iata: string
    icao: string
    name: string
    logo?: string
    country: string
    active: boolean
    createdAt: string
    updatedAt: string
}

export interface AirlineInfo {
    id: number
    iata: string
    icao: string
    name: string
}

export interface Aircraft {
    id: number
    registrationNumber: string
    model: string
    capacity: number
    airlineId: number
    airline: AirlineInfo
    active: boolean
    createdAt: string
    updatedAt: string
}

export interface Route {
    id: number
    name: string
    description: string
    // Mevcut ID alanları (backend için)
    originAirportId: number
    destinationAirportId: number
    viaAirportIds: number[]
    // Yeni IATA alanları (frontend için)
    originAirportIata?: string
    destinationAirportIata?: string
    viaAirportIatas?: string[]
    isDirectFlight?: boolean
    estimatedDuration: number
    active: boolean
    createdAt: string
    updatedAt: string
    isDirectRoute?: boolean | null
    segmentCount?: number | null
    allAirportIds?: number[] | null
    flightCount?: number | null
    originAirport: Airport
    destinationAirport: Airport
    viaAirports: Airport[]
}

// Route create/update için ayrı interface
export interface RouteRequest {
    name: string
    description: string
    originAirportIata: string
    destinationAirportIata: string
    isDirectFlight: boolean
    viaAirportIatas?: string[]
    estimatedDuration: number
    active: boolean
}

export interface AirlineRequest {
    iata: string
    icao: string
    name: string
    logo?: string
    country: string
    active: boolean
}

export interface AirportRequest {
    iata: string
    icao: string
    name: string
    city: string
    country: string
    type: 'INTERNATIONAL' | 'DOMESTIC' | 'MILITARY' | 'CARGO_HUB'
    active: boolean
}

export interface AircraftRequest {
    registrationNumber: string
    model: string
    capacity: number
    airlineId: number
    active: boolean
}

export interface Flight {
    id: number
    flightNumber: string
    airlineId: number
    aircraftId: number
    route: Route
    scheduledDeparture: string
    scheduledArrival: string
    actualDeparture?: string | null
    actualArrival?: string | null
    status: 'SCHEDULED' | 'DELAYED' | 'DEPARTED' | 'EN_ROUTE' | 'ARRIVED' | 'CANCELLED'
    active: boolean
    createdAt: string
    updatedAt: string
    flightDate: string
    isOvernightFlight: boolean
    scheduledDurationMinutes: number
    actualDurationMinutes?: number
    isDelayed: boolean
    airline: Airline
    aircraft: Aircraft
}

// types/api.ts içine ekle
export interface FlightRequest {
  flightNumber: string
  airlineId: number
  aircraftId: number
  routeId: number
  scheduledDeparture: string  // ISO datetime format
  scheduledArrival: string    // ISO datetime format
  actualDeparture?: string    // ISO datetime format
  actualArrival?: string      // ISO datetime format
  status: 'SCHEDULED' | 'DELAYED' | 'DEPARTED' | 'EN_ROUTE' | 'ARRIVED' | 'CANCELLED'
  active?: boolean
}

export interface PageResponse<T> {
    totalElements: number
    totalPages: number
    size: number
    content: T[]
    number: number
    first: boolean
    last: boolean
    numberOfElements: number
    empty: boolean
}

export type UserRole = 'SUPER_ADMIN' | 'ADMIN' | 'OPERATOR' | 'VIEWER'

export interface User {
    id: number
    username: string
    email: string
    fullName: string
    role: UserRole
    active: boolean
    isSuperAdmin?: boolean
    createdAt?: string
    updatedAt?: string
    lastLogin?: string
}

export interface UserRequest {
    username: string
    email: string
    fullName: string
    role: UserRole
    password?: string
    active?: boolean
}

export interface FilterParams {
    status?: string
    date?: string
    airlineId?: number
    originAirportId?: number
    destinationAirportId?: number
    dateRange?: string[]
    page?: number
    size?: number
    [key: string]: any // Index signature ekleyin
}