package main

import (
	"log"
	"sync"
	"time"
)

type Client struct {
	mu         sync.Mutex
	Bucket     float64
	LastRefill time.Time
	LastSeen   time.Time
}

type RateLimiter struct {
	mu         sync.Mutex
	db         map[string]*Client
	RefillRate float64
	MaxTokens  float64
}

func NewLimiter(maxTokens, refillRate float64) *RateLimiter{
	limiter := &RateLimiter{
		mu:         sync.Mutex{},
		db:         make(map[string]*Client),
		RefillRate: refillRate,
		MaxTokens:  maxTokens,
	}
	return limiter
}

func (r *RateLimiter) IsAllowed(key string) bool {
	r.mu.Lock()
	client, ok := r.db[key]
	if !ok {
		client = r.createClient(key)
	}
	r.mu.Unlock()
	client.mu.Lock()
	defer client.mu.Unlock()
	elapsed := time.Since(client.LastRefill).Seconds()
	refill := elapsed * r.RefillRate
	client.Bucket = min(client.Bucket+refill, r.MaxTokens)
	now := time.Now()
	client.LastRefill = now
	client.LastSeen = now
	if client.Bucket < 1 {
		log.Println("Out of tokens..")
		return false
	}
	client.Bucket--
	return true
}

func (r *RateLimiter) createClient(key string) *Client {
	now := time.Now()
	client := &Client{
		mu:         sync.Mutex{},
		Bucket:     r.MaxTokens,
		LastRefill: now,
		LastSeen:   now,
	}
	r.db[key] = client
	return client
}

func (r *RateLimiter) Cleanup(cleanupInterval time.Duration) {
	ticker := time.NewTicker(cleanupInterval)
	for range ticker.C {
		var missingClients []string
		r.mu.Lock()
		for key, client := range r.db {
			if time.Since(client.LastSeen) > time.Minute*10 {
				missingClients = append(missingClients, key)
			}
		}
		r.mu.Unlock()
		if len(missingClients) > 0 {
			r.mu.Lock()
			for _, v := range missingClients {
				log.Printf("Cleaning up client %s", v)
				delete(r.db, v)
			}
			r.mu.Unlock()
		}
	}
}
